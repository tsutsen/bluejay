package com.tsutsen.platformplayer.subscription

import com.tsutsen.platformplayer.api.media.PlatformID
import com.tsutsen.platformplayer.api.media.models.PlatformAuthorLink
import com.tsutsen.platformplayer.api.media.models.contents.IPlatformContent
import com.tsutsen.platformplayer.api.media.models.video.IPlatformVideo
import com.tsutsen.platformplayer.api.media.models.video.SerializedPlatformVideo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class PeekFlagCorrectionTest {
    private val author =
        PlatformAuthorLink(
            PlatformID("YouTube", "UC1", "youtube"),
            "Channel",
            "https://www.youtube.com/channel/UC1",
        )

    private fun video(
        id: String,
        url: String = "https://www.youtube.com/watch?v=$id",
        isLive: Boolean = false,
        isShort: Boolean = false,
    ): SerializedPlatformVideo =
        SerializedPlatformVideo(
            id = PlatformID("YouTube", id, "youtube"),
            name = "Video $id",
            author = author,
            url = url,
            duration = 600,
            viewCount = 10,
            isShort = isShort,
            isLive = isLive,
        )

    private fun IPlatformContent.asVideo(): IPlatformVideo = this as IPlatformVideo

    @Test
    fun `live flag is copied from the cached copy under another url`() {
        val peek = video("a")
        val cached = video("a", url = "https://www.youtube.com/watch?v=a&pp=1", isLive = true)

        val out = PeekFlagCorrection.correct(listOf(peek), listOf(cached)).single().asVideo()

        assertTrue(out.isLive)
        assertFalse(out.isShort)
        assertEquals(peek.url, out.url)
    }

    @Test
    fun `cached shorts tab url marks the peek row as a short`() {
        val peek = video("b")
        val cached = video("b", url = "https://www.youtube.com/shorts/b")

        val out = PeekFlagCorrection.correct(listOf(peek), listOf(cached)).single().asVideo()

        assertTrue(out.isShort)
        assertFalse(out.isLive)
    }

    @Test
    fun `unknown videos are left untouched`() {
        val peek = video("c")

        val out = PeekFlagCorrection.correct(listOf(peek), listOf(video("other"))).single()

        assertSame(peek, out)
    }

    @Test
    fun `already correct flags are left untouched`() {
        val peek = video("d", isLive = true)
        val cached = video("d", isLive = true)

        val out = PeekFlagCorrection.correct(listOf(peek), listOf(cached)).single()

        assertSame(peek, out)
    }

    @Test
    fun `empty channel cache is a pass-through`() {
        val items = listOf(video("e"), video("f"))

        assertEquals(items, PeekFlagCorrection.correct(items, emptyList()))
    }

    @Test
    fun `cached flags never clear what the peek already knows`() {
        val peek = video("g", isShort = true)
        val cached = video("g")

        val out = PeekFlagCorrection.correct(listOf(peek), listOf(cached)).single().asVideo()

        assertTrue(out.isShort)
    }
}
