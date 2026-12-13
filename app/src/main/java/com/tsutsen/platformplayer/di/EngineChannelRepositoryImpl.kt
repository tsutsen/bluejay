package com.tsutsen.platformplayer.di

import com.tsutsen.platformplayer.api.media.models.ResultCapabilities
import com.tsutsen.platformplayer.api.media.models.contents.IPlatformContent
import com.tsutsen.platformplayer.api.media.models.playlists.IPlatformPlaylist
import com.tsutsen.platformplayer.core.data.repository.ChannelContentPage
import com.tsutsen.platformplayer.core.data.repository.ChannelRepository
import com.tsutsen.platformplayer.core.model.Card
import com.tsutsen.platformplayer.core.model.ChannelInfo
import com.tsutsen.platformplayer.logging.Logger
import com.tsutsen.platformplayer.states.EnabledClientResolver
import com.tsutsen.platformplayer.states.*
import com.tsutsen.platformplayer.states.StatePlatform
import com.tsutsen.platformplayer.states.StatePlugins
import com.tsutsen.platformplayer.states.StateSubscriptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * ChannelRepository implementation that bridges to the engine
 * (StatePlatform / StateSubscriptions). Reuses Stage 1's EngineCardMapper
 * and PagerFlow — no duplicate mapping/pagination logic.
 */
@Singleton
class EngineChannelRepositoryImpl
    @Inject
    constructor() : ChannelRepository {
        // Keyed by url+type: a channel's Shorts tab and Videos tab each own
        // their own pager/flow (same url, different content type).
        private val contentFlows = mutableMapOf<String, PagerFlow<IPlatformContent, Card>>()
        private val playlistFlows = mutableMapOf<String, PagerFlow<IPlatformPlaylist, Card>>()

        // Demo mode (Settings > About): demo channel pages
        // (demo://channel/<n>) page the simulated catalog per channel — no
        // engine calls. Next page per demo channel url.
        private val demoChannelPages = mutableMapOf<String, Int>()

        override suspend fun getChannel(url: String): ChannelInfo =
            // Demo mode: simulated channel info, no engine calls.
            if (url.startsWith("demo://channel/")) {
                val n = url.removePrefix("demo://channel/").toIntOrNull() ?: 1
                ChannelInfo(
                    url = url,
                    name = "Demo Channel $n",
                    thumbnail =
                        com.tsutsen.platformplayer.demo.DemoContent.imageUris().getOrNull(n - 1),
                    banner = null,
                    subscribers = 1_000L * n,
                    description = "Demo mode content — no network fetch",
                    links = emptyMap(),
                    isSubscribed = false,
                    notifyEnabled = false,
                )
            } else {
                getRealChannel(url)
            }

        private suspend fun getRealChannel(url: String): ChannelInfo =
            // getChannelCapabilities() runs V8 `busy` on the calling thread —
            // callers use viewModelScope (Main), so dispatch to IO.
            withContext(Dispatchers.IO) {
            val channel = StatePlatform.instance.getChannel(url).await()
            // Source badge only earns its place with >1 enabled source.
            val client = EnabledClientResolver.clientForUrl(url)
            val multiSource = EnabledClientResolver.isMultiSourceEnabled()
            // Shorts tab: only if the plugin's channel capabilities include it
            // (YouTube does; most plugins don't implement the call at all).
            val hasShorts =
                runCatching {
                    client?.getChannelCapabilities()?.types?.contains(ResultCapabilities.TYPE_SHORTS)
                }.getOrNull() == true
            return@withContext ChannelInfo(
                url = channel.url,
                name = channel.name,
                thumbnail = channel.thumbnail,
                banner = channel.banner,
                subscribers = channel.subscribers,
                description = channel.description,
                links = channel.links,
                isSubscribed = StateSubscriptions.instance.isSubscribed(channel.url),
                notifyEnabled = StateSubscriptions.instance.getSubscription(channel.url)?.doNotifications == true,
                sourceIconUrl =
                    if (multiSource && client != null) StatePlugins.instance.getPluginIconUriOrNull(client.id) else null,
                hasShorts = hasShorts,
            )
            }

        override fun isSubscribed(url: String): Boolean = StateSubscriptions.instance.isSubscribed(url)

        override fun isNotificationsEnabled(url: String): Boolean =
            StateSubscriptions.instance.getSubscription(url)?.doNotifications == true

        override suspend fun toggleNotifications(url: String): Boolean {
            val sub = StateSubscriptions.instance.getSubscription(url)
            if (sub == null) return false
            sub.doNotifications = !sub.doNotifications
            sub.saveAsync()
            return sub.doNotifications
        }

        override suspend fun toggleSubscription(url: String): Boolean {
            // Demo mode: simulated channels can't be subscribed to.
            if (url.startsWith("demo://channel/")) return false
            if (StateSubscriptions.instance.isSubscribed(url)) {
                StateSubscriptions.instance.removeSubscription(url, isUserAction = true)
            } else {
                try {
                    // getChannel() runs V8 `busy` — keep it off the main thread
                    // (callers use viewModelScope).
                    val channel = withContext(Dispatchers.IO) { StatePlatform.instance.getChannel(url).await() }
                    StateSubscriptions.instance.addSubscription(channel)
                } catch (e: Exception) {
                    // Unsubscribing never fails; subscribing needs a live
                    // channel fetch — surface it as a no-op, not a crash.
                    Logger.w("ChannelRepo", "subscribe failed for $url", e)
                }
            }
            return StateSubscriptions.instance.isSubscribed(url)
        }

        // Pager construction and page loads execute source-plugin JS, which
        // the V8 engine refuses to run on the main thread — so every engine
        // call here is dispatched to IO ("Cannot run on main thread").
        override suspend fun loadInitialContents(url: String, type: String?): ChannelContentPage =
            // Demo mode: the demo channel's deterministic pages.
            if (url.startsWith("demo://channel/")) {
                demoChannelPages[url] = 1
                ChannelContentPage(demoChannelCards(url, 1), hasMore = true, error = null)
            } else {
                loadRealInitialContents(url, type)
            }

        private suspend fun loadRealInitialContents(url: String, type: String?): ChannelContentPage =
            withContext(Dispatchers.IO) {
                // Fresh flow per open: a cached flow keeps the previous
                // visit's pager position and would start mid-window.
                val flow = try {
                    newContentFlow(url, type).also { contentFlows[flowKey(url, type)] = it }
                } catch (e: Exception) {
                    // The engine throws ScriptException when the source
                    // plugin's HTTP call fails (e.g. network stall -> 408).
                    // Surface it as a page error, not a crash.
                    Logger.w("ChannelRepo", "loadInitialContents failed for $url", e)
                    return@withContext ChannelContentPage(emptyList(), hasMore = false, error = e.message ?: "Failed to load channel contents")
                }
                val cards = flow.loadInitial()
                ChannelContentPage(cards, flow.hasMore, flow.error)
            }

        override suspend fun loadNextPage(url: String, type: String?): ChannelContentPage =
            // Demo mode: advance the demo channel's page counter.
            if (url.startsWith("demo://channel/")) {
                val page = (demoChannelPages[url] ?: 1) + 1
                demoChannelPages[url] = page
                ChannelContentPage(demoChannelCards(url, page), hasMore = true, error = null)
            } else {
                loadRealNextPage(url, type)
            }

        private suspend fun loadRealNextPage(url: String, type: String?): ChannelContentPage =
            withContext(Dispatchers.IO) {
                val flow = contentFlowFor(url, type)
                flow.loadNextPage()
                ChannelContentPage(flow.items, flow.hasMore, flow.error)
            }

        override suspend fun loadPlaylists(url: String): List<Card> =
            withContext(Dispatchers.IO) {
                val flow = try {
                    newPlaylistFlow(url).also { playlistFlows[url] = it }
                } catch (e: Exception) {
                    Logger.w("ChannelRepo", "loadPlaylists failed for $url", e)
                    return@withContext emptyList()
                }
                flow.loadInitial()
                // Don't present a plugin failure as "this channel has no
                // playlists": surface it so the tab can show an error/retry
                // card instead of a silently empty list.
                flow.error?.let { throw IllegalStateException(it) }
                flow.items
            }

        /** Demo mode: the demo channel's cards for a page (filtered by channel). */
        private fun demoChannelCards(url: String, page: Int): List<Card> =
            com.tsutsen.platformplayer.demo.DemoContent.cards(page).filter { it.authorUrl == url }

        private fun flowKey(url: String, type: String?): String = "$url|${type ?: ""}"

        private fun contentFlowFor(url: String, type: String?): PagerFlow<IPlatformContent, Card> =
            contentFlows.getOrPut(flowKey(url, type)) { newContentFlow(url, type) }

        private fun newContentFlow(url: String, type: String?): PagerFlow<IPlatformContent, Card> {
            val client =
                EnabledClientResolver.clientForUrl(url)
                    ?: throw IllegalStateException("No client found for channel url: $url")
            return PagerFlow(
                StatePlatform.instance.getChannelContent(client, url, type),
                { content -> EngineCardMapper.toCard(content) },
                { it.id },
            )
        }

        private fun playlistFlowFor(url: String): PagerFlow<IPlatformPlaylist, Card> = playlistFlows.getOrPut(url) { newPlaylistFlow(url) }

        private fun newPlaylistFlow(url: String): PagerFlow<IPlatformPlaylist, Card> =
            PagerFlow(
                StatePlatform.instance.getChannelPlaylists(url),
                { content -> EngineCardMapper.toCard(content) },
                { it.id },
            )
    }
