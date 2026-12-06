package com.tsutsen.platformplayer.feature.settings.impl

import android.content.Context
import android.graphics.Typeface
import android.net.Uri
import android.provider.OpenableColumns
import java.io.File

/**
 * On-disk storage for user-picked theme fonts.
 *
 * Fonts are copied out of the picked document (content URIs are not durable)
 * into `filesDir/theme_fonts/`. A [com.tsutsen.platformplayer.core.datastore.model.CustomTheme]
 * stores only the file names (one per font class), so the settings JSON stays
 * small; theme export embeds the bytes and import writes them back under the
 * new theme id.
 */
internal object ThemeFontStorage {
    private const val DIR = "theme_fonts"

    private val ID_PREFIX =
        Regex("^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}_")
    private val TIMESTAMP_SUFFIX = Regex("_[0-9]{10,}$")

    /** Human-readable stem from a stored file name (drops id + timestamp). */
    fun humanName(fileName: String): String {
        var stem = fileName.substringAfterLast('/').substringBeforeLast('.')
        // Older imports could carry the source theme id as well as the new
        // one; strip every leading id rather than only the first.
        while (true) {
            val stripped = stem.replaceFirst(ID_PREFIX, "")
            if (stripped == stem) break
            stem = stripped
        }
        return stem.replace(TIMESTAMP_SUFFIX, "").ifBlank { fileName }
    }

    fun dir(context: Context): File = File(context.filesDir, DIR).apply { mkdirs() }

    fun file(context: Context, name: String): File = File(dir(context), name)

    fun readBytes(context: Context, name: String): ByteArray? =
        runCatching { file(context, name).takeIf { it.isFile }?.readBytes() }.getOrNull()

    fun delete(context: Context, name: String) {
        runCatching { file(context, name).delete() }
    }

    /**
     * Copies [uri] into the theme font dir under [themeId] and returns the
     * stored file name, or null when the file cannot be read or is not a
     * usable font. Old files are not deleted here: the editor removes every
     * file the saved theme no longer references (including files picked and
     * then replaced mid-session).
     */
    fun import(context: Context, themeId: String, uri: Uri): String? =
        runCatching {
            val display = displayName(context, uri)
            val ext =
                display.substringAfterLast('.', "")
                    .lowercase()
                    .takeIf { it.length in 1..5 }
                    ?: "ttf"
            val safeStem =
                display
                    .substringBeforeLast('.', display)
                    .replace(Regex("[^A-Za-z0-9_-]+"), "-")
                    .trim('-')
                    .ifEmpty { "font" }
            // Timestamp the name so replacing a font with the same display
            // name changes the theme's reference and the preview reloads it.
            val fileName = "${themeId}_${safeStem}_${System.currentTimeMillis()}.$ext"
            val target = File(dir(context), fileName)
            context.contentResolver.openInputStream(uri)?.use { input ->
                target.outputStream().use { output -> input.copyTo(output) }
            } ?: return null
            if (target.length() == 0L) {
                target.delete()
                return null
            }
            // Fail fast on non-font data instead of rendering a broken family.
            Typeface.createFromFile(target)
            return fileName
        }.getOrNull()

    /** Writes embedded export bytes under [name]; returns the file name. */
    fun write(context: Context, name: String, bytes: ByteArray): String? =
        runCatching {
            val target = File(dir(context), name)
            target.writeBytes(bytes)
            if (target.length() == 0L) {
                target.delete()
                return null
            }
            Typeface.createFromFile(target)
            name
        }.getOrNull()

    private fun displayName(context: Context, uri: Uri): String =
        context.contentResolver
            .query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor -> if (cursor.moveToFirst()) cursor.getString(0) else null }
            ?: uri.lastPathSegment
            ?: "font.ttf"
}
