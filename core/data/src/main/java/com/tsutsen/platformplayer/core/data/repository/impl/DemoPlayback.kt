package com.tsutsen.platformplayer.core.data.repository.impl

/**
 * Deterministic derivation for demo-mode content, keyed by a single seed.
 *
 * Lives in core/data (not the app module) so both the feed surfaces
 * (via the app's DemoContent) and the demo playback branch in
 * [PlayerRepositoryImpl] share ONE source of truth for the title / channel /
 * duration formulas — a demo card tapped in the feed always resolves to the
 * same title during playback.
 *
 * Demo urls are `demo://video/<page>/<index>`; the seed is
 * `page * 1000 + index`, so pages are stable across reloads and paging.
 */
object DemoPlayback {
    const val URL_PREFIX = "demo://video/"
    const val SOURCE_ID = "demo"

    /** Number of bundled demo images (demo_1..demo_N in core/ui drawable-nodpi). */
    const val IMAGE_COUNT = 18

    // Base artwork titles, one per bundled demo image.
    val TITLES =
        listOf(
            "Van Gogh — Self-portrait study",
            "Dunes at Carson Desert, Nevada",
            "A Sheet of Studies and Sketches",
            "The Biglin Brothers Turning the Stake",
            "Twilight in the Wilderness",
            "Winter Trees Reflected in a Pond",
            "The Great Wave off Kanagawa",
            "Mona Lisa",
            "Girl with a Pearl Earring",
            "The Starry Night",
            "The Hay Wain",
            "Wanderer above the Sea of Fog",
            "The Kiss",
            "A Sunday on La Grande Jatte",
            "The Scream",
            "Whistler's Mother",
            "The Birth of Venus",
            "Impression, Sunrise",
        )
    private val SUFFIXES =
        listOf(
            "",
            " — full documentary",
            " — restored print",
            " — commentary",
            " — remastered",
        )

    private val DESCRIPTIONS =
        listOf(
            "Lorem ipsum dolor sit amet, consectetur adipiscing elit. Integer posuere erat a " +
                "ante venenatis dapibus posuere velit aliquet. Cras mattis consectetur purus sit " +
                "amet fermentum. Donec ullamcorper nulla non metus auctor fringilla.",
            "Lorem ipsum dolor sit amet, consectetur adipiscing elit. Vestibulum id ligula " +
                "porta felis euismod semper. Maecenas faucibus mollis interdum. Aenean lacinia " +
                "bibendum nulla sed consectetur.",
            "Lorem ipsum dolor sit amet, consectetur adipiscing elit. Etiam porta sem malesuada " +
                "magna mollis euismod. Nullam quis risus eget urna mollis ornare vel eu leo. " +
                "Morbi leo risus, porta ac consectetur ac, vestibulum at eros.",
        )

    /** Seed for a demo url: `page * 1000 + index` (stable per page/index). */
    fun seedFor(page: Int, index: Int): Long = page * 1000L + index

    /** @return (page, index) of a `demo://video/...` url, or null when it isn't one. */
    fun parseUrl(url: String): Pair<Int, Int>? {
        if (!url.startsWith(URL_PREFIX)) return null
        val parts = url.removePrefix(URL_PREFIX).split('/')
        val page = parts.getOrNull(0)?.toIntOrNull() ?: return null
        val index = parts.getOrNull(1)?.toIntOrNull() ?: return null
        return page to index
    }

    /** Deterministic title: base artwork title cycling with a suffix. */
    fun title(seed: Long): String {
        val base = TITLES[(seed % TITLES.size).toInt()]
        val suffix = SUFFIXES[((seed / TITLES.size) % SUFFIXES.size).toInt()]
        return base + suffix
    }

    /** Placeholder description for the video page. */
    fun description(seed: Long): String = DESCRIPTIONS[(seed % DESCRIPTIONS.size).toInt()]

    /** Deterministic channel name (Demo Channel 1..4). */
    fun channel(seed: Long): String = "Demo Channel ${(seed % 4) + 1}"

    /** Deterministic channel url — also the demo SubscriptionCreator id. */
    fun channelUrl(seed: Long): String = "demo://channel/${(seed % 4) + 1}"

    /** Deterministic duration, 4-60 minutes. */
    fun durationMs(seed: Long): Long = (4 + (seed * 37 % 57)) * 60L * 1000L

    /** Deterministic view count. */
    fun viewCount(seed: Long): Long = 1_000 + (seed * 7_919L) % 4_000_000L

    /** Deterministic published offset, 0-29 days back from now. */
    fun publishedAt(seed: Long): Long =
        System.currentTimeMillis() - (seed % 30) * 24L * 60 * 60 * 1000

    /** Drawable resource name of the card thumbnail (demo_1 .. demo_6). */
    fun thumbnailResName(seed: Long): String = "demo_${(seed % IMAGE_COUNT) + 1}"

    /** Drawable resource name of the channel avatar (offset so it differs from the thumbnail). */
    fun avatarResName(seed: Long): String = "demo_${((seed / 3) % IMAGE_COUNT) + 1}"
}
