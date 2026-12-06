package com.tsutsen.platformplayer.feature.settings.impl

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.util.Base64
import androidx.core.app.ShareCompat
import androidx.core.content.FileProvider
import com.tsutsen.platformplayer.core.datastore.model.CustomTheme
import com.tsutsen.platformplayer.core.datastore.model.SurfaceStyle
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.InputStream
import java.util.UUID
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.decodeFromJsonElement
import kotlinx.serialization.json.jsonPrimitive

/**
 * Theme export/import (Settings > Appearance > Custom themes).
 *
 * Export is a ZIP archive so binary assets travel with the theme:
 *
 * ```
 * manifest.json                          type + format version + asset list
 * theme.json                             the serialized CustomTheme (no device paths)
 * fonts/<name>.<ext>                     the theme's custom font, if any
 * textures/<surface>/texture.<ext>       per-surface textures, if any
 * ```
 *
 * The manifest's `assets` list is the authoritative mapping from a logical
 * asset id (`font`, `surface:<key>:texture`) to a zip entry. Adding a new
 * texture layer later means adding an id/slot and a field on the theme model;
 * the archive layout does not need to be re-parsed by filename heuristics.
 *
 * Version policy: bump [THEME_VERSION] whenever a new asset slot or theme
 * field that carries an asset is introduced. Older builds reject the newer
 * archive instead of silently importing it, dropping the unknown assets and
 * writing that loss back on the next export.
 *
 * Import also accepts the older single-file JSON envelope (with its base64
 * `fontData`) and a bare CustomTheme object, so pre-ZIP exports keep working.
 */
@Serializable
internal data class ThemeTransferEnvelope(
    /** Always [THEME_TYPE]; rejected on import if it differs. */
    @SerialName("type") val type: String = THEME_TYPE,
    /** Envelope version; 3 introduced the manifest asset list. */
    @SerialName("version") val version: Int = THEME_VERSION,
    /** The exported theme, exactly as it is persisted. */
    @SerialName("theme") val theme: CustomTheme,
    /** Base64 bytes of the theme's custom font file (legacy JSON exports). */
    @SerialName("fontData") val fontData: String? = null,
)

/**
 * One binary asset inside the archive. [id] is a logical slot, [path] the zip
 * entry. Ids are namespaced so new overlay layers can be added without
 * changing how existing assets are resolved.
 */
@Serializable
internal data class ThemeAsset(
    val id: String,
    val path: String,
)

@Serializable
private data class ThemeManifest(
    val type: String = THEME_TYPE,
    val version: Int = THEME_VERSION,
    /** Empty in older archives: those fall back to the legacy `fonts/`/`textures/` layout. */
    val assets: List<ThemeAsset> = emptyList(),
)

/** A parsed legacy JSON export plus its optional embedded font bytes. */
internal data class ImportedTheme(
    val theme: CustomTheme,
    val fontData: String?,
)

private const val THEME_TYPE = "bluejay-theme"

/**
 * 2 = theme carries its own thumbnail/font/rounding settings and the ZIP
 * layout adds `manifest.json`, `fonts/` and `textures/`.
 * 3 = manifest carries a logical asset list; older values still import.
 */
private const val THEME_VERSION = 3

private const val ZIP_MANIFEST = "manifest.json"
private const val ZIP_THEME = "theme.json"
private const val ZIP_FONTS = "fonts/"
private const val ZIP_TEXTURES = "textures/"

/** Manifest asset ids. Future overlays use e.g. `surface:<key>:overlay`. */
private const val ASSET_FONT = "font"
private const val ASSET_SURFACE_PREFIX = "surface:"
private const val ASSET_SURFACE_TEXTURE_SUFFIX = ":texture"

/** Zip entry name for a surface's base texture. */
private const val TEXTURE_SLOT = "texture"

private val TEXTURE_EXTENSIONS = setOf("jpg", "jpeg", "png", "webp")
private val FONT_EXTENSIONS = setOf("ttf", "otf")
private val SAFE_KEY = Regex("[A-Za-z0-9_-]{1,64}")

/** Bounds for hostile/oversized archives; refused as a whole on overflow. */
private const val MAX_ARCHIVE_ENTRIES = 256
private const val MAX_ENTRY_BYTES = 8L * 1024 * 1024
private const val MAX_ARCHIVE_BYTES = 32L * 1024 * 1024

private val themeJson = Json {
    ignoreUnknownKeys = true
    encodeDefaults = true
}

/**
 * Parse a legacy single-file JSON export. Accepts the enveloped format and,
 * as a fallback, a bare [CustomTheme] object (round-trip of older/manual
 * exports). Returns null if the payload is malformed, the envelope type is
 * unknown, or the theme itself is not usable (blank name).
 */
internal fun decodeImportedTheme(text: String): ImportedTheme? =
    runCatching {
        val root = themeJson.parseToJsonElement(text)
        require(root is JsonObject)
        // Envelope validation: unknown type or future version is rejected.
        val type = root["type"]?.jsonPrimitive?.content
        val version = root["version"]?.jsonPrimitive?.content?.toIntOrNull()
        if (type != null && type != THEME_TYPE) return null
        if (version != null && version > THEME_VERSION) return null
        val payload = root["theme"] ?: root
        val theme = themeJson.decodeFromJsonElement<CustomTheme>(payload)
        if (theme.name.isBlank()) return null
        ImportedTheme(theme, root["fontData"]?.jsonPrimitive?.contentOrNull)
    }.getOrNull()

/**
 * Read a theme from a picked document: ZIP archive (current) or legacy JSON.
 * Assets are written under the imported theme's fresh id; the returned theme
 * points at those local copies. Returns null for anything malformed.
 */
internal fun readImportedTheme(context: Context, uri: Uri, existingIds: Set<String>): CustomTheme? {
    val bytes =
        context.contentResolver
            .openInputStream(uri)
            ?.use { it.readBounded(MAX_ARCHIVE_BYTES) }
            ?: return null
    return if (bytes.startsWithZipSignature()) {
        readThemeZip(context, bytes, existingIds)
    } else {
        readLegacyJsonTheme(context, bytes.decodeToString(), existingIds)
    }
}

private fun readLegacyJsonTheme(
    context: Context,
    text: String,
    existingIds: Set<String>,
): CustomTheme? {
    val imported = decodeImportedTheme(text) ?: return null
    val id = freshThemeId(imported.theme.id, existingIds)
    // JSON exports cannot carry texture files: drop any absolute paths they
    // may contain instead of importing dangling/host paths.
    var theme =
        imported.theme.copy(
            id = id,
            surfaceStyles = imported.theme.surfaceStyles.mapValues { (_, style) ->
                style.copy(texturePath = null)
            },
        )
    val fontBytes =
        imported.fontData?.let { encoded ->
            runCatching { Base64.decode(encoded, Base64.DEFAULT) }.getOrNull()
        }
    theme =
        if (fontBytes != null) {
            val name = fontFileName(id, imported.theme.customFont ?: "font.ttf")
            theme.copy(customFont = ThemeFontStorage.write(context, name, fontBytes))
        } else {
            theme.copy(customFont = null)
        }
    return theme
}

private fun readThemeZip(
    context: Context,
    bytes: ByteArray,
    existingIds: Set<String>,
): CustomTheme? {
    val parsed = parseThemeArchive(bytes) ?: return null
    val id = freshThemeId(parsed.theme.id, existingIds)
    val theme = parsed.theme.copy(id = id)
    return if (parsed.legacyAssets) {
        applyLegacyAssets(context, theme, id, parsed.entries)
    } else {
        applyManifestAssets(context, theme, id, parsed.assets, parsed.entries)
    }
}

/**
 * A validated theme archive, before its binaries are written to app storage.
 * Split out from [readThemeZip] so the format rules (version gate, path
 * safety, path neutralization) can be unit-tested without an Android Context.
 */
internal data class ParsedThemeArchive(
    val theme: CustomTheme,
    /** Manifest asset refs; empty for pre-3 archives. */
    val assets: List<ThemeAsset>,
    /** Size- and path-checked zip entries. */
    val entries: Map<String, ByteArray>,
    /** True when the archive used the old flat `fonts/`/`textures/` layout. */
    val legacyAssets: Boolean,
)

/**
 * Parses and validates a ZIP theme. Returns null on a malformed archive, an
 * unknown type, a newer format version, or a theme without a usable name.
 * Device paths in `theme.json` are stripped: binary assets are only ever
 * re-linked from validated entries.
 */
internal fun parseThemeArchive(bytes: ByteArray): ParsedThemeArchive? {
    val entries = unzip(bytes) ?: return null
    val manifestText = entries[ZIP_MANIFEST]?.decodeToString() ?: return null
    val manifest =
        runCatching { themeJson.decodeFromString<ThemeManifest>(manifestText) }.getOrNull()
            ?: return null
    if (manifest.type != THEME_TYPE || manifest.version > THEME_VERSION) return null
    val themeText = entries[ZIP_THEME]?.decodeToString() ?: return null
    val decoded =
        runCatching { themeJson.decodeFromString<CustomTheme>(themeText) }.getOrNull()
            ?: return null
    if (decoded.name.isBlank()) return null

    val theme =
        decoded.copy(
            customFont = null,
            surfaceStyles = decoded.surfaceStyles.mapValues { (_, style) ->
                style.copy(texturePath = null)
            },
        )
    return ParsedThemeArchive(
        theme = theme,
        assets = manifest.assets,
        entries = entries,
        legacyAssets = manifest.assets.isEmpty(),
    )
}

/**
 * Current layout: resolve each logical asset id to its entry. Unknown ids are
 * ignored, so a reader that understands version N can still load a manifest
 * that only adds assets it does not know about (the version gate makes that
 * a non-issue for user data, but it keeps the parser lenient).
 */
private fun applyManifestAssets(
    context: Context,
    theme: CustomTheme,
    themeId: String,
    assets: List<ThemeAsset>,
    entries: Map<String, ByteArray>,
): CustomTheme {
    var result = theme
    for (asset in assets) {
        if (!isSafeArchivePath(asset.path)) continue
        val bytes = entries[asset.path] ?: continue
        if (asset.id == ASSET_FONT) {
            val name = fontFileName(themeId, asset.path)
            ThemeFontStorage.write(context, name, bytes)?.let { result = result.copy(customFont = it) }
            continue
        }
        val key = parseSurfaceTextureAssetId(asset.id) ?: continue
        val path =
            saveTexture(context, themeId, key, extensionOf(asset.path), bytes) ?: continue
        result = result.withSurfaceTexture(key, path)
    }
    return result
}

/** Pre-3 layout: first `fonts/` entry plus flat `textures/<key>.<ext>` files. */
private fun applyLegacyAssets(
    context: Context,
    theme: CustomTheme,
    themeId: String,
    entries: Map<String, ByteArray>,
): CustomTheme {
    var result = theme
    entries.entries
        .firstOrNull {
            it.key.startsWith(ZIP_FONTS) &&
                !it.key.endsWith("/") &&
                isSafeArchivePath(it.key)
        }
        ?.let { (entryName, fontBytes) ->
            val name = fontFileName(themeId, entryName)
            ThemeFontStorage.write(context, name, fontBytes)?.let {
                result = result.copy(customFont = it)
            }
        }

    for ((entryName, textureBytes) in entries) {
        if (!entryName.startsWith(ZIP_TEXTURES) || entryName.endsWith("/")) continue
        if (!isSafeArchivePath(entryName)) continue
        val fileName = entryName.removePrefix(ZIP_TEXTURES)
        if (fileName.contains('/')) continue
        val key = fileName.substringBeforeLast('.').takeIf { isSafeAssetKey(it) } ?: continue
        val path =
            saveTexture(context, themeId, key, extensionOf(fileName), textureBytes) ?: continue
        result = result.withSurfaceTexture(key, path)
    }
    return result
}

private fun surfaceTextureAssetId(key: String): String =
    "$ASSET_SURFACE_PREFIX$key$ASSET_SURFACE_TEXTURE_SUFFIX"

private fun parseSurfaceTextureAssetId(id: String): String? {
    if (!id.startsWith(ASSET_SURFACE_PREFIX) || !id.endsWith(ASSET_SURFACE_TEXTURE_SUFFIX)) {
        return null
    }
    val key =
        id.substring(
            ASSET_SURFACE_PREFIX.length,
            id.length - ASSET_SURFACE_TEXTURE_SUFFIX.length,
        )
    return key.takeIf { isSafeAssetKey(it) }
}

private fun CustomTheme.withSurfaceTexture(key: String, path: String): CustomTheme {
    val base = surfaceStyles[key] ?: SurfaceStyle()
    return copy(surfaceStyles = surfaceStyles + (key to base.copy(texturePath = path)))
}

private fun freshThemeId(id: String, existingIds: Set<String>): String {
    var result = id
    while (result in existingIds) result = UUID.randomUUID().toString()
    return result
}

/** `<themeId>_Electrolize-Regular_1699.ttf` -> "Electrolize-Regular". */
private fun fontStem(name: String?): String? =
    name
        ?.substringBeforeLast('.')
        ?.substringAfter('_')
        ?.substringBeforeLast('_')
        ?.takeIf { it.isNotBlank() }

/** Build a safe on-disk font name from an archive entry (never a raw path). */
private fun fontFileName(themeId: String, archivePath: String): String {
    val base = archivePath.substringAfterLast('/').ifBlank { "font.ttf" }
    val ext =
        base.substringAfterLast('.', "").lowercase().takeIf { it in FONT_EXTENSIONS } ?: "ttf"
    val stem =
        base.substringBeforeLast('.', base)
            .replace(Regex("[^A-Za-z0-9_-]+"), "-")
            .trim('-')
            .ifEmpty { "font" }
    return "${themeId}_$stem.$ext"
}

private fun isSafeAssetKey(key: String): Boolean = SAFE_KEY.matches(key)

/**
 * Reject absolute paths, drive letters and `..` segments. Zip entry names are
 * attacker-controlled, so nothing derived from them may escape the target dir.
 */
private fun isSafeArchivePath(path: String): Boolean =
    path.isNotBlank() &&
        !path.startsWith('/') &&
        !path.startsWith('\\') &&
        !path.contains('\\') &&
        !path.contains(':') &&
        path.split('/').none { it.isEmpty() || it == "." || it == ".." }

private fun extensionOf(path: String): String =
    path.substringAfterLast('/').substringAfterLast('.', "").lowercase()

private fun saveTexture(
    context: Context,
    themeId: String,
    key: String,
    ext: String,
    bytes: ByteArray,
): String? =
    runCatching {
        if (!isSafeAssetKey(key)) return null
        val safeExt = ext.takeIf { it in TEXTURE_EXTENSIONS } ?: "jpg"
        val dir = File(File(context.filesDir, "theme_textures"), themeId).apply { mkdirs() }
        val file = File(dir, "$key.$safeExt")
        file.writeBytes(bytes)
        if (file.length() == 0L) {
            file.delete()
            null
        } else {
            file.absolutePath
        }
    }.getOrNull()

private fun unzip(bytes: ByteArray): Map<String, ByteArray>? =
    runCatching {
        val result = LinkedHashMap<String, ByteArray>()
        var remaining = MAX_ARCHIVE_BYTES
        ZipInputStream(ByteArrayInputStream(bytes)).use { zip ->
            var entry: ZipEntry? = zip.nextEntry
            var count = 0
            while (entry != null) {
                if (++count > MAX_ARCHIVE_ENTRIES) return null
                if (!entry.isDirectory && isSafeArchivePath(entry.name)) {
                    val data =
                        zip.readBounded(minOf(remaining, MAX_ENTRY_BYTES)) ?: return null
                    remaining -= data.size
                    result[entry.name] = data
                }
                zip.closeEntry()
                entry = zip.nextEntry
            }
        }
        result
    }.getOrNull()

/** Reads at most [maxBytes]; returning null aborts an oversized archive. */
private fun InputStream.readBounded(maxBytes: Long): ByteArray? {
    if (maxBytes <= 0L) return null
    val out = ByteArrayOutputStream()
    val buffer = ByteArray(8192)
    var total = 0L
    while (true) {
        val read = read(buffer)
        if (read < 0) break
        total += read
        if (total > maxBytes) return null
        out.write(buffer, 0, read)
    }
    return out.toByteArray()
}

private fun ByteArray.startsWithZipSignature(): Boolean =
    size >= 4 &&
        this[0] == 0x50.toByte() &&
        this[1] == 0x4B.toByte() &&
        this[2] == 0x03.toByte() &&
        this[3] == 0x04.toByte()

/** A resolved asset plus the bytes to write at its entry. */
private class PendingAsset(
    val asset: ThemeAsset,
    val bytes: ByteArray,
)

/**
 * Share a theme as a ZIP archive: written to the cache "shares" dir (same spot
 * the library backup exporter uses), exposed through the app's FileProvider
 * and handed to the system share sheet.
 */
internal fun exportTheme(context: Context, theme: CustomTheme) {
    val assets = collectAssets(context, theme)
    val shareDir = File(context.cacheDir, "shares").apply { mkdirs() }
    val safeName = theme.name.replace(Regex("[^A-Za-z0-9_-]+"), "_").trim('_').ifEmpty { "theme" }
    val file = File(shareDir, "bluejay-theme-$safeName.zip")
    file.outputStream().use { output ->
        ZipOutputStream(output).use { zip ->
            zip.putNextEntry(ZipEntry(ZIP_MANIFEST))
            zip.write(themeJson.encodeToString(ThemeManifest(assets = assets.map { it.asset })).toByteArray())
            zip.closeEntry()

            zip.putNextEntry(ZipEntry(ZIP_THEME))
            zip.write(themeJson.encodeToString(neutralizePaths(theme)).toByteArray())
            zip.closeEntry()

            for (pending in assets) {
                zip.putNextEntry(ZipEntry(pending.asset.path))
                zip.write(pending.bytes)
                zip.closeEntry()
            }
        }
    }

    // The FileProvider authority is a build-type resValue in the app module,
    // so resolve it from the merged manifest at runtime instead of hardcoding.
    // The lookup itself must never make export fail (some Android versions
    // restrict GET_PROVIDERS); the authority is the package name in every
    // flavor, so fall back to it.
    val authority =
        runCatching {
            context.packageManager
                .getPackageInfo(context.packageName, PackageManager.GET_PROVIDERS)
                .providers
                ?.firstOrNull { it.name == FileProvider::class.java.name }
                ?.authority
        }.getOrNull()
            ?: context.packageName

    val uri = FileProvider.getUriForFile(context, authority, file)
    val intent =
        ShareCompat.IntentBuilder(context)
            .setType("application/zip")
            .setStream(uri)
            .intent
            // The settings screen's context is normally the Activity, but the
            // chooser must also work from a non-Activity host.
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
    context.startActivity(Intent.createChooser(intent, null))
}

/** Collects every binary the theme references, with its logical id. */
private fun collectAssets(context: Context, theme: CustomTheme): List<PendingAsset> {
    val assets = ArrayList<PendingAsset>()
    theme.customFont?.let { name ->
        ThemeFontStorage.readBytes(context, name)?.let { bytes ->
            if (bytes.isNotEmpty()) {
                val ext =
                    name.substringAfterLast('.', "").lowercase()
                        .takeIf { it in FONT_EXTENSIONS } ?: "ttf"
                val stem = fontStem(name) ?: "font"
                assets += PendingAsset(ThemeAsset(ASSET_FONT, "$ZIP_FONTS$stem.$ext"), bytes)
            }
        }
    }
    for ((key, style) in theme.surfaceStyles) {
        if (!isSafeAssetKey(key)) continue
        val path = style.texturePath ?: continue
        val texture = File(path)
        if (!texture.isFile) continue
        val ext = texture.extension.lowercase().takeIf { it in TEXTURE_EXTENSIONS } ?: "jpg"
        assets +=
            PendingAsset(
                ThemeAsset(surfaceTextureAssetId(key), "$ZIP_TEXTURES$key/$TEXTURE_SLOT.$ext"),
                texture.readBytes(),
            )
    }
    return assets
}

/**
 * The serialized theme must not leak device file paths: fonts/textures travel
 * as zip entries and are re-linked to local copies on import.
 *
 * Any future field that points at a local asset must be nulled here too.
 */
private fun neutralizePaths(theme: CustomTheme): CustomTheme =
    theme.copy(
        customFont = null,
        surfaceStyles = theme.surfaceStyles.mapValues { (_, style) -> style.copy(texturePath = null) },
    )
