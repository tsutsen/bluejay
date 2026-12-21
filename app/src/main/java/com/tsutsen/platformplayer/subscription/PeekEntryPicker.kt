package com.tsutsen.platformplayer.subscription

import java.time.OffsetDateTime

/**
 * Picks the genuinely new entries out of a channel peek (RSS) result.
 *
 * Peek entries are publish-ordered (newest first), but plugins report
 * YouTube's `<updated>` as the date, and YouTube bumps it on every edit - an
 * old video can look fresh. Walking in order and stopping at the first entry
 * that is already cached or provably older than the last full fetch keeps
 * those bumped entries out: because the feed is ordered by publish date,
 * every entry after such an entry is older still.
 */
internal object PeekEntryPicker {
    /** A cached copy of an entry; [date] is null when the row has no usable date. */
    data class Known(val date: OffsetDateTime?)

    data class Selection<T>(val items: List<T>, val newestDate: OffsetDateTime)

    fun <T> select(
        entries: List<T>,
        dateOf: (T) -> OffsetDateTime?,
        urlOf: (T) -> String,
        knownOf: (String) -> Known?,
        lastVideoUpdate: OffsetDateTime,
        maxItems: Int,
    ): Selection<T> {
        val items = mutableListOf<T>()
        var newest = OffsetDateTime.MIN
        for (entry in entries) {
            val date = dateOf(entry) ?: continue
            if (newest == OffsetDateTime.MIN) newest = date
            val known = knownOf(urlOf(entry))
            if (known != null) {
                // Known video: the cached copy carries the real date.
                if (items.isEmpty()) newest = known.date ?: OffsetDateTime.MIN
                break
            }
            if (date <= lastVideoUpdate) break
            if (items.size >= maxItems) break
            items.add(entry)
        }
        return Selection(items, newest)
    }
}
