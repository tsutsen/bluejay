package com.tsutsen.platformplayer.feature.settings.impl

import java.io.ByteArrayOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Format rules for theme archives. These guard the forward-compatibility
 * contract: newer formats are rejected instead of being silently imported,
 * and unknown manifest fields/assets are tolerated within a known version.
 */
class ThemeSettingsTransferTest {
    @Test
    fun `version 3 manifest resolves logical asset ids`() {
        val parsed =
            parseThemeArchive(
                zip(
                    "manifest.json" to
                        """
                        {
                          "type": "bluejay-theme",
                          "version": 3,
                          "generator": "future-app",
                          "assets": [
                            {"id": "surface:videoCard:texture", "path": "textures/videoCard/texture.png"},
                            {"id": "surface:dock:overlay", "path": "textures/dock/overlay.png"},
                            {"id": "font", "path": "fonts/Inter.ttf"}
                          ]
                        }
                        """.trimIndent(),
                    "theme.json" to
                        """
                        {
                          "id": "theme-1",
                          "name": "Archive",
                          "primary": -16777216,
                          "surfaceStyles": {
                            "videoCard": {"colorArgb": 123, "texturePath": "/data/user/0/app/x.jpg"}
                          }
                        }
                        """.trimIndent(),
                    "textures/videoCard/texture.png" to "png-bytes",
                    "textures/dock/overlay.png" to "overlay-bytes",
                    "fonts/Inter.ttf" to "font-bytes",
                ),
            ) ?: error("valid v3 archive rejected")

        assertEquals(
            listOf("surface:videoCard:texture", "surface:dock:overlay", "font"),
            parsed.assets.map { it.id },
        )
        assertFalse(parsed.legacyAssets)
        assertEquals("png-bytes", parsed.entries["textures/videoCard/texture.png"]?.decodeToString())
        // Host paths from theme.json must never survive parsing.
        assertEquals(123L, parsed.theme.surfaceStyles.getValue("videoCard").colorArgb)
        assertNull(parsed.theme.surfaceStyles.getValue("videoCard").texturePath)
    }

    @Test
    fun `newer format versions are rejected instead of silently degraded`() {
        val parsed =
            parseThemeArchive(
                zip(
                    "manifest.json" to """{"type":"bluejay-theme","version":4,"assets":[]}""",
                    "theme.json" to """{"id":"t","name":"Future","primary":1}""",
                ),
            )
        assertNull(parsed)
    }

    @Test
    fun `unknown theme type is rejected`() {
        val parsed =
            parseThemeArchive(
                zip(
                    "manifest.json" to """{"type":"other-theme","version":3}""",
                    "theme.json" to """{"id":"t","name":"Nope","primary":1}""",
                ),
            )
        assertNull(parsed)
    }

    @Test
    fun `pre-3 archive keeps the flat font and texture layout`() {
        val parsed =
            parseThemeArchive(
                zip(
                    "manifest.json" to """{"type":"bluejay-theme","version":2}""",
                    "theme.json" to
                        """
                        {
                          "id": "old",
                          "name": "Old ZIP",
                          "primary": 1,
                          "surfaceStyles": {"videoCard": {"colorArgb": 7, "texturePath": "/tmp/x.jpg"}}
                        }
                        """.trimIndent(),
                    "fonts/Font.ttf" to "ttf",
                    "textures/videoCard.jpg" to "jpg",
                ),
            ) ?: error("valid v2 archive rejected")

        assertTrue(parsed.legacyAssets)
        assertTrue(parsed.assets.isEmpty())
        assertNotNull(parsed.entries["fonts/Font.ttf"])
        assertNotNull(parsed.entries["textures/videoCard.jpg"])
        assertNull(parsed.theme.surfaceStyles.getValue("videoCard").texturePath)
    }

    @Test
    fun `path traversal entries are dropped from the archive`() {
        val parsed =
            parseThemeArchive(
                zip(
                    "manifest.json" to """{"type":"bluejay-theme","version":3}""",
                    "theme.json" to """{"id":"t","name":"Traversal","primary":1}""",
                    "../evil.png" to "evil",
                    "/absolute.png" to "evil",
                    "textures/ok.png" to "ok",
                ),
            ) ?: error("archive rejected")

        assertNull(parsed.entries["../evil.png"])
        assertNull(parsed.entries["/absolute.png"])
        assertNotNull(parsed.entries["textures/ok.png"])
    }

    @Test
    fun `legacy JSON envelope still decodes`() {
        val decoded =
            decodeImportedTheme(
                """
                {
                  "type": "bluejay-theme",
                  "version": 2,
                  "theme": {"id": "legacy", "name": "Legacy", "primary": 255},
                  "fontData": "AA=="
                }
                """.trimIndent(),
            ) ?: error("legacy envelope rejected")

        assertEquals("Legacy", decoded.theme.name)
        assertEquals("AA==", decoded.fontData)
    }

    @Test
    fun `future JSON envelope is rejected`() {
        val decoded =
            decodeImportedTheme(
                """
                {
                  "type": "bluejay-theme",
                  "version": 99,
                  "theme": {"id": "future", "name": "Future", "primary": 255}
                }
                """.trimIndent(),
            )
        assertNull(decoded)
    }

    @Test
    fun `bare theme object still decodes`() {
        val decoded =
            decodeImportedTheme("""{"id":"bare","name":"Bare","primary":42}""")
                ?: error("bare theme rejected")
        assertEquals("Bare", decoded.theme.name)
        assertNull(decoded.fontData)
    }

    private fun zip(vararg entries: Pair<String, String>): ByteArray {
        val out = ByteArrayOutputStream()
        ZipOutputStream(out).use { zip ->
            for ((name, content) in entries) {
                zip.putNextEntry(ZipEntry(name))
                zip.write(content.toByteArray())
                zip.closeEntry()
            }
        }
        return out.toByteArray()
    }
}
