package com.tsutsen.platformplayer.feature.settings.impl

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.core.app.ShareCompat
import androidx.core.content.FileProvider
import com.tsutsen.platformplayer.core.datastore.model.CustomTheme
import com.tsutsen.platformplayer.core.datastore.model.FontChoice
import com.tsutsen.platformplayer.core.datastore.model.SurfaceStyle
import com.tsutsen.platformplayer.core.datastore.model.ThemeFonts
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.InputStream
import java.util.UUID
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/*
 * Theme export/import (Settings > Appearance > Custom themes).
 *
 * A theme travels as a ZIP archive so binary assets go with it:
 *
 * ```
 * manifest.json                          type + format version + asset list
 * theme.json                             the serialized CustomTheme (no device paths)
 * fonts/<name>.<ext>                     body/heading/small custom fonts, if any
 * textures/<surface>/texture.<ext>       per-surface textures, if any
 * ```
 *
 * The manifest's `assets` list is the authoritative mapping from a logical
 * asset id (`font:body`, `font:heading`, `font:small`,
 * `surface:<key>:texture`) to a zip entry. Adding a new asset slot later
 * means adding an id/slot and a field on the theme model; the archive layout
 * does not need to be re-parsed by filename heuristics.
 *
 * Version policy: bump [THEME_VERSION] whenever a new asset slot or theme
 * field that carries an asset is introduced. Older builds reject the newer
 * archive instead of silently importing it, dropping the unknown assets and
 * writing that loss back on the next export.
 */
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
    val assets: List<ThemeAsset> = emptyList(),
)

private const val THEME_TYPE = "bluejay-theme"

/** First shipped theme archive format; bump when assets/slots change. */
private const val THEME_VERSION = 1

private const val ZIP_MANIFEST = "manifest.json"
private const val ZIP_THEME = "theme.json"
private const val ZIP_FONTS = "fonts/"
private const val ZIP_TEXTURES = "textures/"

/** Manifest asset ids. Future overlays use e.g. `surface:<key>:overlay`. */
private const val ASSET_FONT_BODY = "font:body"
private const val ASSET_FONT_HEADING = "font:heading"
private const val ASSET_FONT_SMALL = "font:small"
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
 * Read a theme from a picked document. Only ZIP archives are accepted; the
 * returned theme points at local copies written under its fresh id. Returns
 * null for anything malformed.
 */
internal fun readImportedTheme(context: Context, uri: Uri, existingIds: Set<String>): CustomTheme? {
    val bytes =
        context.contentResolver
            .openInputStream(uri)
            ?.use { it.readBounded(MAX_ARCHIVE_BYTES) }
            ?: return null
    if (!bytes.startsWithZipSignature()) return null
    return readThemeZip(context, bytes, existingIds)
}

private fun readThemeZip(
    context: Context,
    bytes: ByteArray,
    existingIds: Set<String>,
): CustomTheme? {
    val parsed = parseThemeArchive(bytes) ?: return null
    val id = freshThemeId(parsed.theme.id, existingIds)
    val theme = parsed.theme.copy(id = id)
    return applyManifestAssets(context, theme, id, parsed.assets, parsed.entries)
}

/**
 * A validated theme archive, before its binaries are written to app storage.
 * Split out from [readThemeZip] so the format rules (version gate, path
 * safety, path neutralization) can be unit-tested without an Android Context.
 */
internal data class ParsedThemeArchive(
    val theme: CustomTheme,
    val assets: List<ThemeAsset>,
    /** Size- and path-checked zip entries. */
    val entries: Map<String, ByteArray>,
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
            fonts = decoded.fonts.withoutCustomFonts(),
            surfaceStyles = decoded.surfaceStyles.mapValues { (_, style) ->
                style.copy(texturePath = null)
            },
        )
    return ParsedThemeArchive(theme = theme, assets = manifest.assets, entries = entries)
}

/**
 * Resolves each logical asset id to its entry. Unknown ids are ignored, so a
 * reader that understands version N can still load a manifest that only adds
 * assets it does not know about (the version gate makes that a non-issue for
 * user data, but it keeps the parser lenient).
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
        if (isFontAssetId(asset.id)) {
            val name = fontFileName(themeId, asset.path)
            ThemeFontStorage.write(context, name, bytes)?.let { written ->
                result = result.withFontAsset(asset.id, written)
            }
            continue
        }
        val key = parseSurfaceTextureAssetId(asset.id) ?: continue
        val path =
            saveTexture(context, themeId, key, extensionOf(asset.path), bytes) ?: continue
        result = result.withSurfaceTexture(key, path)
    }
    return result
}

private fun isFontAssetId(id: String): Boolean =
    id == ASSET_FONT_BODY || id == ASSET_FONT_HEADING || id == ASSET_FONT_SMALL

private fun CustomTheme.withFontAsset(assetId: String, name: String): CustomTheme {
    val updated =
        when (assetId) {
            ASSET_FONT_HEADING ->
                fonts.copy(heading = (fonts.heading ?: FontChoice()).copy(customFont = name))
            ASSET_FONT_SMALL ->
                fonts.copy(small = (fonts.small ?: FontChoice()).copy(customFont = name))
            else ->
                fonts.copy(body = (fonts.body ?: FontChoice()).copy(customFont = name))
        }
    return copy(fonts = updated)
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

/** Build a safe on-disk font name from an archive entry (never a raw path). */
private fun fontFileName(themeId: String, archivePath: String): String {
    val base = archivePath.substringAfterLast('/').ifBlank { "font.ttf" }
    val ext =
        base.substringAfterLast('.', "").lowercase().takeIf { it in FONT_EXTENSIONS } ?: "ttf"
    val stem =
        ThemeFontStorage.humanName(base)
            .replace(Regex("[^A-Za-z0-9_-]+"), "-")
            .trim('-')
            .ifEmpty { "font" }
    return "${themeId}_$stem.$ext"
}

/** Clean archive entry name for a stored font file. */
private fun archiveFontFileName(name: String): String {
    val ext =
        name.substringAfterLast('.', "").lowercase().takeIf { it in FONT_EXTENSIONS } ?: "ttf"
    val stem =
        ThemeFontStorage.humanName(name)
            .replace(Regex("[^A-Za-z0-9_-]+"), "-")
            .trim('-')
            .ifEmpty { "font" }
    return "$stem.$ext"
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

/** Logical asset refs plus the unique files to write into the archive. */
private class PendingAssets(
    val refs: List<ThemeAsset> = emptyList(),
    val files: Map<String, ByteArray> = emptyMap(),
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
            zip.write(themeJson.encodeToString(ThemeManifest(assets = assets.refs)).toByteArray())
            zip.closeEntry()

            zip.putNextEntry(ZipEntry(ZIP_THEME))
            zip.write(themeJson.encodeToString(neutralizePaths(theme)).toByteArray())
            zip.closeEntry()

            for ((path, bytes) in assets.files) {
                zip.putNextEntry(ZipEntry(path))
                zip.write(bytes)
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
private fun collectAssets(context: Context, theme: CustomTheme): PendingAssets {
    val refs = ArrayList<ThemeAsset>()
    val files = LinkedHashMap<String, ByteArray>()

    // A class that inherits body has no customFont and contributes no asset.
    fun addFont(id: String, choice: FontChoice?) {
        val name = choice?.customFont ?: return
        val bytes = ThemeFontStorage.readBytes(context, name)?.takeIf { it.isNotEmpty() } ?: return
        var path = "$ZIP_FONTS${archiveFontFileName(name)}"
        val existing = files[path]
        if (existing != null && !existing.contentEquals(bytes)) {
            // Same display name, different file: fall back to the stored
            // (unique) file name so the two assets do not overwrite one another.
            path = "$ZIP_FONTS${name.replace(Regex("[^A-Za-z0-9._-]+"), "-")}"
        }
        files.putIfAbsent(path, bytes)
        refs += ThemeAsset(id, path)
    }
    addFont(ASSET_FONT_BODY, theme.fonts.body)
    addFont(ASSET_FONT_HEADING, theme.fonts.heading)
    addFont(ASSET_FONT_SMALL, theme.fonts.small)

    for ((key, style) in theme.surfaceStyles) {
        if (!isSafeAssetKey(key)) continue
        val path = style.texturePath ?: continue
        val texture = File(path)
        if (!texture.isFile) continue
        val ext = texture.extension.lowercase().takeIf { it in TEXTURE_EXTENSIONS } ?: "jpg"
        val entry = "$ZIP_TEXTURES$key/$TEXTURE_SLOT.$ext"
        files[entry] = texture.readBytes()
        refs += ThemeAsset(surfaceTextureAssetId(key), entry)
    }
    return PendingAssets(refs, files)
}

private fun ThemeFonts.withoutCustomFonts(): ThemeFonts =
    copy(
        body = body?.copy(customFont = null),
        heading = heading?.copy(customFont = null),
        small = small?.copy(customFont = null),
    )

/**
 * The serialized theme must not leak device file paths: fonts/textures travel
 * as zip entries and are re-linked to local copies on import.
 *
 * Any future field that points at a local asset must be nulled here too.
 */
private fun neutralizePaths(theme: CustomTheme): CustomTheme =
    theme.copy(
        fonts = theme.fonts.withoutCustomFonts(),
        surfaceStyles = theme.surfaceStyles.mapValues { (_, style) -> style.copy(texturePath = null) },
    )
