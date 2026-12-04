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
 * manifest.json          type + format version
 * theme.json             the serialized CustomTheme (no device paths)
 * fonts/<name>.ttf       the theme's custom font, if any
 * textures/<key>.jpg     per-surface textures, if any
 * ```
 *
 * Import also accepts the older single-file JSON envelope (with its base64
 * `fontData`) and a bare CustomTheme object, so pre-ZIP exports keep working.
 */
@Serializable
internal data class ThemeTransferEnvelope(
    /** Always [THEME_TYPE]; rejected on import if it differs. */
    @SerialName("type") val type: String = THEME_TYPE,
    /** Envelope version; 2 added per-theme thumbnails/font/rounding. */
    @SerialName("version") val version: Int = 2,
    /** The exported theme, exactly as it is persisted. */
    @SerialName("theme") val theme: CustomTheme,
    /** Base64 bytes of the theme's custom font file (legacy JSON exports). */
    @SerialName("fontData") val fontData: String? = null,
)

@Serializable
private data class ThemeManifest(
    val type: String = THEME_TYPE,
    val version: Int = THEME_VERSION,
)

/** A parsed legacy JSON export plus its optional embedded font bytes. */
internal data class ImportedTheme(
    val theme: CustomTheme,
    val fontData: String?,
)

private const val THEME_TYPE = "bluejay-theme"

/**
 * 2 = theme carries its own thumbnail/font/rounding settings; the ZIP layout
 * also adds `manifest.json`, `fonts/` and `textures/`. Older JSON files still
 * import (their new fields default to null).
 */
private const val THEME_VERSION = 2

private const val ZIP_MANIFEST = "manifest.json"
private const val ZIP_THEME = "theme.json"
private const val ZIP_FONTS = "fonts/"
private const val ZIP_TEXTURES = "textures/"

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
        context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: return null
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
    var theme = imported.theme.copy(id = id)
    val fontBytes =
        imported.fontData?.let { encoded ->
            runCatching { Base64.decode(encoded, Base64.DEFAULT) }.getOrNull()
        }
    val oldName = theme.customFont
    theme =
        if (fontBytes != null) {
            val ext = oldName?.substringAfterLast('.', "ttf") ?: "ttf"
            val stem = fontStem(oldName) ?: "font"
            theme.copy(
                customFont = ThemeFontStorage.write(context, "${id}_${stem}.$ext", fontBytes),
            )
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

    val id = freshThemeId(decoded.id, existingIds)
    var theme = decoded.copy(id = id, customFont = null)

    // Custom font.
    entries.entries
        .firstOrNull { it.key.startsWith(ZIP_FONTS) && !it.key.endsWith("/") }
        ?.let { (entryName, fontBytes) ->
            val fileName = entryName.removePrefix(ZIP_FONTS)
            if (fileName.isNotBlank()) {
                theme =
                    theme.copy(
                        customFont =
                            ThemeFontStorage.write(context, "${id}_$fileName", fontBytes),
                    )
            }
        }

    // Per-surface textures: written to the same layout the editor uses
    // (filesDir/theme_textures/<themeId>/<key>.<ext>) and re-linked in the
    // imported theme.
    var styles = theme.surfaceStyles
    for ((entryName, textureBytes) in entries) {
        if (!entryName.startsWith(ZIP_TEXTURES) || entryName.endsWith("/")) continue
        val fileName = entryName.removePrefix(ZIP_TEXTURES)
        val key = fileName.substringBeforeLast('.')
        if (key.isBlank()) continue
        val ext = fileName.substringAfterLast('.', "jpg").ifBlank { "jpg" }
        val path = saveTexture(context, id, key, ext, textureBytes) ?: continue
        val base = styles[key] ?: SurfaceStyle()
        styles = styles + (key to base.copy(texturePath = path))
    }
    if (styles !== theme.surfaceStyles) theme = theme.copy(surfaceStyles = styles)
    return theme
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

private fun saveTexture(
    context: Context,
    themeId: String,
    key: String,
    ext: String,
    bytes: ByteArray,
): String? =
    runCatching {
        val dir = File(File(context.filesDir, "theme_textures"), themeId).apply { mkdirs() }
        val file = File(dir, "$key.$ext")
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
        ZipInputStream(ByteArrayInputStream(bytes)).use { zip ->
            var entry: ZipEntry? = zip.nextEntry
            while (entry != null) {
                if (!entry.isDirectory) result[entry.name] = zip.readBytes()
                zip.closeEntry()
                entry = zip.nextEntry
            }
        }
        result
    }.getOrNull()

private fun ByteArray.startsWithZipSignature(): Boolean =
    size >= 4 &&
        this[0] == 0x50.toByte() &&
        this[1] == 0x4B.toByte() &&
        this[2] == 0x03.toByte() &&
        this[3] == 0x04.toByte()

/**
 * Share a theme as a ZIP archive: written to the cache "shares" dir (same spot
 * the library backup exporter uses), exposed through the app's FileProvider
 * and handed to the system share sheet.
 */
internal fun exportTheme(context: Context, theme: CustomTheme) {
    val shareDir = File(context.cacheDir, "shares").apply { mkdirs() }
    val safeName = theme.name.replace(Regex("[^A-Za-z0-9_-]+"), "_").trim('_').ifEmpty { "theme" }
    val file = File(shareDir, "bluejay-theme-$safeName.zip")
    file.outputStream().use { output ->
        ZipOutputStream(output).use { zip ->
            zip.putNextEntry(ZipEntry(ZIP_MANIFEST))
            zip.write(themeJson.encodeToString(ThemeManifest()).toByteArray())
            zip.closeEntry()

            zip.putNextEntry(ZipEntry(ZIP_THEME))
            zip.write(themeJson.encodeToString(neutralizePaths(theme)).toByteArray())
            zip.closeEntry()

            theme.customFont?.let { name ->
                ThemeFontStorage.readBytes(context, name)?.let { bytes ->
                    val ext = name.substringAfterLast('.', "ttf")
                    val stem = fontStem(name) ?: "font"
                    zip.putNextEntry(ZipEntry("$ZIP_FONTS$stem.$ext"))
                    zip.write(bytes)
                    zip.closeEntry()
                }
            }

            for ((key, style) in theme.surfaceStyles) {
                val path = style.texturePath ?: continue
                val texture = File(path)
                if (!texture.isFile) continue
                val ext = texture.extension.ifBlank { "jpg" }
                zip.putNextEntry(ZipEntry("$ZIP_TEXTURES$key.$ext"))
                zip.write(texture.readBytes())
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

/**
 * The serialized theme must not leak device file paths: fonts/textures travel
 * as zip entries and are re-linked to local copies on import.
 */
private fun neutralizePaths(theme: CustomTheme): CustomTheme =
    theme.copy(
        customFont = null,
        surfaceStyles = theme.surfaceStyles.mapValues { (_, style) -> style.copy(texturePath = null) },
    )
