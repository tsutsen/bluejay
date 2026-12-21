package com.tsutsen.platformplayer.subscription

import java.time.OffsetDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PeekEntryPickerTest {
    private data class Entry(val url: String, val date: OffsetDateTime?)

    private fun d(value: String): OffsetDateTime = OffsetDateTime.parse(value)

    private val lastUpdate = d("2026-12-20T00:00:00Z")

    private fun select(
        entries: List<Entry>,
        known: Map<String, OffsetDateTime?> = emptyMap(),
        lastVideoUpdate: OffsetDateTime = lastUpdate,
        maxItems: Int = 15,
    ): PeekEntryPicker.Selection<Entry> =
        PeekEntryPicker.select(
            entries,
            { it.date },
            { it.url },
            { url ->
                known.entries
                    .firstOrNull { it.key == url }
                    ?.let { PeekEntryPicker.Known(it.value) }
            },
            lastVideoUpdate,
            maxItems,
        )

    @Test
    fun `old video bumped by an edit is not treated as new`() {
        // YouTube's <updated> is recent for both, but both are already cached.
        val selection =
            select(
                listOf(
                    Entry("a", d("2026-12-19T10:00:00Z")),
                    Entry("b", d("2026-12-18T10:00:00Z")),
                ),
                known =
                    mapOf(
                        "a" to d("2025-01-02T10:00:00Z"),
                        "b" to d("2024-11-02T10:00:00Z"),
                    ),
            )
        assertTrue(selection.items.isEmpty())
        assertEquals(d("2025-01-02T10:00:00Z"), selection.newestDate)
    }

    @Test
    fun `single new upload before a known entry is kept`() {
        val selection =
            select(
                listOf(
                    Entry("new", d("2026-12-21T09:00:00Z")),
                    Entry("prev", d("2026-12-15T09:00:00Z")),
                ),
                known = mapOf("prev" to d("2026-12-15T09:00:00Z")),
            )
        assertEquals(listOf("new"), selection.items.map { it.url })
        assertEquals(d("2026-12-21T09:00:00Z"), selection.newestDate)
    }

    @Test
    fun `multiple new uploads are kept until the first known entry`() {
        val selection =
            select(
                listOf(
                    Entry("new1", d("2026-12-21T09:00:00Z")),
                    Entry("new2", d("2026-12-19T09:00:00Z")),
                    Entry("prev", d("2026-12-10T09:00:00Z")),
                ),
                known = mapOf("prev" to d("2026-12-10T09:00:00Z")),
            )
        assertEquals(listOf("new1", "new2"), selection.items.map { it.url })
    }

    @Test
    fun `entry dated before the last fetch stops the scan`() {
        val selection =
            select(
                listOf(
                    Entry("old", d("2026-12-10T09:00:00Z")),
                    Entry("older", d("2026-12-01T09:00:00Z")),
                ),
            )
        assertTrue(selection.items.isEmpty())
        assertEquals(d("2026-12-10T09:00:00Z"), selection.newestDate)
    }

    @Test
    fun `cached entry without a date still stops the scan`() {
        val selection =
            select(
                listOf(
                    Entry("new", d("2026-12-21T09:00:00Z")),
                    Entry("prev", d("2026-12-15T09:00:00Z")),
                ),
                known = mapOf("prev" to null),
            )
        assertEquals(listOf("new"), selection.items.map { it.url })
        assertEquals(d("2026-12-21T09:00:00Z"), selection.newestDate)
    }

    @Test
    fun `entries are capped`() {
        val entries = (1..5).map { Entry("v$it", d("2026-12-21T0$it:00:00Z")) }
        val selection = select(entries, maxItems = 2)
        assertEquals(listOf("v1", "v2"), selection.items.map { it.url })
    }

    @Test
    fun `entries without a date are skipped`() {
        val selection =
            select(
                listOf(
                    Entry("nodate", null),
                    Entry("new", d("2026-12-21T09:00:00Z")),
                ),
            )
        assertEquals(listOf("new"), selection.items.map { it.url })
    }

    @Test
    fun `empty peek keeps the minimum date`() {
        val selection = select(emptyList())
        assertTrue(selection.items.isEmpty())
        assertEquals(OffsetDateTime.MIN, selection.newestDate)
    }
}
