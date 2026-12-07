package com.tsutsen.platformplayer.feature.settings.impl

import com.tsutsen.platformplayer.core.datastore.model.FontChoice
import com.tsutsen.platformplayer.core.datastore.model.FontFamily
import com.tsutsen.platformplayer.core.datastore.model.ThemeFonts
import com.tsutsen.platformplayer.core.datastore.model.resolve
import java.io.ByteArrayOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Format rules for theme archives, plus the font-class inheritance contract.
 * Newer formats are rejected instead of being silently degraded, and
 * heading/small inherit the body font unless explicitly overridden.
 */
class ThemeSettingsTransferTest {
    @Test
    fun `manifest resolves logical asset ids`() {
        val parsed =
            parseThemeArchive(
                zip(
                    "manifest.json" to
                        """
                        {
                          "type": "bluejay-theme",
                          "version": 1,
                          "generator": "future-app",
                          "assets": [
                            {"id": "font:body", "path": "fonts/body.ttf"},
                            {"id": "font:heading", "path": "fonts/heading.ttf"},
                            {"id": "surface:videoCard:texture", "path": "textures/videoCard/texture.png"}
                          ]
                        }
                        """.trimIndent(),
                    "theme.json" to
                        """
                        {
                          "id": "theme-1",
                          "name": "Archive",
                          "primary": -16777216,
                          "uiRounding": 40,
                          "iconWeight": 650,
                          "iconPack": "lucide",
                          "fonts": {
                            "body": {"family": "INTER", "customFont": "/data/user/0/app/body.ttf"},
                            "heading": {"family": "ROBOTO", "customFont": "/data/user/0/app/head.ttf"},
                            "small": null
                          },
                          "surfaceStyles": {
                            "videoCard": {"colorArgb": 123, "texturePath": "/data/user/0/app/x.jpg"}
                          }
                        }
                        """.trimIndent(),
                    "fonts/body.ttf" to "body-bytes",
                    "fonts/heading.ttf" to "heading-bytes",
                    "textures/videoCard/texture.png" to "png-bytes",
                ),
            ) ?: error("valid archive rejected")

        assertEquals(
            listOf("font:body", "font:heading", "surface:videoCard:texture"),
            parsed.assets.map { it.id },
        )
        assertEquals("body-bytes", parsed.entries["fonts/body.ttf"]?.decodeToString())
        // Host paths from theme.json must never survive parsing.
        assertEquals(FontFamily.INTER, parsed.theme.fonts.body?.family)
        assertNull(parsed.theme.fonts.body?.customFont)
        assertEquals(FontFamily.ROBOTO, parsed.theme.fonts.heading?.family)
        assertNull(parsed.theme.fonts.heading?.customFont)
        assertEquals(123L, parsed.theme.surfaceStyles.getValue("videoCard").colorArgb)
        assertNull(parsed.theme.surfaceStyles.getValue("videoCard").texturePath)
        // Scalar appearance fields survive the archive round trip.
        assertEquals(40, parsed.theme.uiRounding)
        assertEquals(650, parsed.theme.iconWeight)
        assertEquals("lucide", parsed.theme.iconPack)
    }

    @Test
    fun `newer format versions are rejected instead of silently degraded`() {
        val parsed =
            parseThemeArchive(
                zip(
                    "manifest.json" to """{"type":"bluejay-theme","version":2,"assets":[]}""",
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
                    "manifest.json" to """{"type":"other-theme","version":1}""",
                    "theme.json" to """{"id":"t","name":"Nope","primary":1}""",
                ),
            )
        assertNull(parsed)
    }

    @Test
    fun `path traversal entries are dropped from the archive`() {
        val parsed =
            parseThemeArchive(
                zip(
                    "manifest.json" to """{"type":"bluejay-theme","version":1}""",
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
    fun `body custom font propagates to headings and small`() {
        val body = FontChoice(FontFamily.INTER, "body.ttf")
        val resolved = ThemeFonts(body = body).resolve(FontFamily.DEFAULT)

        assertEquals(body, resolved.body)
        assertEquals(body, resolved.heading)
        assertEquals(body, resolved.small)
    }

    @Test
    fun `explicit heading override leaves small inheriting body`() {
        val body = FontChoice(FontFamily.INTER)
        val heading = FontChoice(FontFamily.ROBOTO)
        val resolved = ThemeFonts(body = body, heading = heading).resolve(FontFamily.DEFAULT)

        assertEquals(body, resolved.body)
        assertEquals(heading, resolved.heading)
        assertEquals(body, resolved.small)
    }

    @Test
    fun `small override is independent of body`() {
        val body = FontChoice(FontFamily.INTER)
        val small = FontChoice(FontFamily.DEFAULT, "small.otf")
        val resolved = ThemeFonts(body = body, small = small).resolve(FontFamily.DEFAULT)

        assertEquals(body, resolved.body)
        assertEquals(body, resolved.heading)
        assertEquals(small, resolved.small)
    }

    @Test
    fun `body null inherits the app default`() {
        val resolved = ThemeFonts().resolve(FontFamily.OPEN_SANS)
        val expected = FontChoice(FontFamily.OPEN_SANS)

        assertEquals(expected, resolved.body)
        assertEquals(expected, resolved.heading)
        assertEquals(expected, resolved.small)
        assertTrue(resolved.body.customFont == null)
    }

    @Test
    fun `stored font names produce clean labels`() {
        assertEquals(
            "Roboto-Regular",
            ThemeFontStorage.humanName(
                "b19c8413-ae37-403a-a20e-6d4d7a13d5f0_Roboto-Regular_1796562067910.ttf",
            ),
        )
        assertEquals(
            "My_Font",
            ThemeFontStorage.humanName(
                "b19c8413-ae37-403a-a20e-6d4d7a13d5f0_My_Font_1796562067910.ttf",
            ),
        )
        assertEquals("Inter", ThemeFontStorage.humanName("Inter.ttf"))
        assertEquals(
            "Roboto-Regular",
            ThemeFontStorage.humanName(
                "11111111-1111-1111-1111-111111111111_73ea872f-c6c4-4c13-b535-5141e34fcc60_Roboto-Regular_1796562067910.ttf",
            ),
        )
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
