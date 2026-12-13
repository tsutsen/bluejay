package com.tsutsen.platformplayer.feature.channel.impl

import com.tsutsen.platformplayer.core.designsystem.theme.BluejayTokens

import com.tsutsen.platformplayer.core.designsystem.theme.Tokens
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.PlaylistPlay
import androidx.compose.material.icons.filled.ShortText
import androidx.compose.material.icons.filled.VideoCall
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.SmartDisplay
import androidx.compose.material.icons.outlined.WebStories
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import com.tsutsen.platformplayer.core.designsystem.icon.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.ToggleButtonShapes
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.tsutsen.platformplayer.core.designsystem.layout.AppHeader
import com.tsutsen.platformplayer.core.designsystem.component.ContentCard
import com.tsutsen.platformplayer.core.designsystem.component.ContentCardInnerGap
import com.tsutsen.platformplayer.core.designsystem.component.ContainerLayout
import com.tsutsen.platformplayer.core.designsystem.component.ErrorState
import com.tsutsen.platformplayer.core.designsystem.component.LoadingState
import com.tsutsen.platformplayer.core.designsystem.component.BottomLoadMoreBox
import com.tsutsen.platformplayer.core.designsystem.component.VideoCard
import com.tsutsen.platformplayer.core.designsystem.component.VideoCardShorts
import com.tsutsen.platformplayer.core.designsystem.component.VideoContainer
import com.tsutsen.platformplayer.core.designsystem.component.rememberIsWide
import com.tsutsen.platformplayer.core.model.Card
import com.tsutsen.platformplayer.core.model.PlaylistCard
import com.tsutsen.platformplayer.core.navigation.Navigator
import com.tsutsen.platformplayer.core.ui.AsyncImage
import com.tsutsen.platformplayer.core.ui.R
import com.tsutsen.platformplayer.feature.library.impl.PlaylistCardView
import com.tsutsen.platformplayer.feature.library.impl.VideoOptionsSheetHost
import com.tsutsen.platformplayer.feature.player.impl.PlayerViewModel
import java.text.NumberFormat
import com.tsutsen.platformplayer.core.model.VideoCard as CoreVideoCard

/**
 * Channel detail screen: hero header, Videos / Playlists / About tabs.
 * Portrait: top TabRow. Wide: 80 dp vertical icon rail on the right.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ChannelScreen(
    channelUrl: String,
    onBack: () -> Unit,
    navigator: Navigator,
    playerViewModel: PlayerViewModel = hiltViewModel(),
    viewModel: ChannelViewModel = hiltViewModel(),
) {
    val gridColumns by viewModel.gridColumns.collectAsState()
    val uiState by viewModel.uiState.collectAsState()
    val isWide = rememberIsWide()
    // Selected by identity, not by index: the Shorts tab appears
    // asynchronously (once the channel reports shorts), and an index-based
    // selection made before that shift pointed at the wrong tab afterwards
    // (Playlists rendered as Shorts and never loaded).
    var selectedTabId by remember { mutableStateOf(ChannelTabId.VIDEOS) }
    var optionsCard by remember { mutableStateOf<CoreVideoCard?>(null) }
    val refreshState = rememberPullToRefreshState()

    LaunchedEffect(channelUrl) {
        viewModel.load(channelUrl)
    }

    val loaded = uiState as? ChannelViewModel.ChannelUiState.Loaded

    Column(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.fillMaxWidth()) {
            loaded?.channel?.banner?.let { bannerUrl ->
                ChannelBannerCover(bannerUrl, modifier = Modifier.matchParentSize())
            }
            // Badge-row readability: opaque surface on the left, fading to
            // transparent toward the right (fade starts ~70%).
            Box(
                modifier =
                    Modifier
                        .matchParentSize()
                        .background(
                            Brush.horizontalGradient(
                                0f to MaterialTheme.colorScheme.surface,
                                0.7f to MaterialTheme.colorScheme.surface,
                                1f to MaterialTheme.colorScheme.surface.copy(alpha = 0f),
                            ),
                        ),
            )
            AppHeader(
                title = {
                    loaded?.let { state ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            AsyncImage(
                                url = state.channel.thumbnail,
                                contentDescription = null,
                                modifier =
                                    Modifier
                                        .size(36.dp)
                                        .clip(CircleShape),
                                contentScale = ContentScale.Crop,
                            )
                            Column(
                                modifier =
                                    Modifier
                                        .padding(start = Tokens.SpaceMd)
                                        .weight(1f),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(
                                        text = state.channel.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    // Source badge — present only when the
                                    // app has >1 enabled source.
                                    state.channel.sourceIconUrl?.let { iconUrl ->
                                        AsyncImage(
                                            url = iconUrl,
                                            contentDescription = stringResource(R.string.channel_source_cd),
                                            modifier =
                                                Modifier
                                                    .padding(start = Tokens.SpaceXs)
                                                    .size(Tokens.IconSm)
                                                    .clip(RoundedCornerShape(BluejayTokens().radius.xs)),
                                            contentScale = ContentScale.FillBounds,
                                        )
                                    }
                                }
                                // The plugin reports 0 when it couldn't read the
                                // count (transient response / stale source);
                                // don't claim the channel has zero subscribers.
                                if (state.channel.subscribers > 0) {
                                    Text(
                                        text = stringResource(
                                            R.string.channel_subscribers_count,
                                            formatSubscribers(state.channel.subscribers),
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    } ?: Text(stringResource(R.string.channel_title))
                },
                leading = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.common_back_cd),
                        )
                    }
                },
                actions = {
                    loaded?.let { state ->
                        // Bell only makes sense on a subscribed channel.
                        if (state.isSubscribed) {
                            IconButton(onClick = { viewModel.toggleNotify() }) {
                                Icon(
                                    imageVector =
                                        if (state.notifyEnabled) {
                                            Icons.Filled.Notifications
                                        } else {
                                            Icons.Filled.NotificationsOff
                                        },
                                    contentDescription =
                                        if (state.notifyEnabled) {
                                            stringResource(R.string.channel_notifications_on)
                                        } else {
                                            stringResource(R.string.channel_notifications_off)
                                        },
                                )
                            }
                        }
                        // Expressive + state-driven: filled to subscribe,
                        // tonal once subscribed.
                        if (state.isSubscribed) {
                            FilledTonalButton(onClick = { viewModel.toggleSubscription() }) {
                                Text(stringResource(R.string.channel_subscribed))
                            }
                        } else {
                            Button(onClick = { viewModel.toggleSubscription() }) {
                                Text(stringResource(R.string.channel_subscribe))
                            }
                        }
                    }
                },
            )
        }

        when (val state = uiState) {
            is ChannelViewModel.ChannelUiState.Loading -> {
                LoadingState()
            }

            is ChannelViewModel.ChannelUiState.Error -> {
                ErrorState(
                    message = state.message,
                    onRetry = { viewModel.retry() },
                )
            }

            is ChannelViewModel.ChannelUiState.Loaded -> {
                val onCardClick: (Card) -> Unit = { card ->
                    when (card) {
                        is CoreVideoCard -> playerViewModel.play(card)
                        is PlaylistCard -> navigator.navigateToPlaylist(card.url)
                        else -> Unit
                    }
                }
                // Shorts tab is capability-gated: tab indices shift when it
                // is present (Videos=0, Shorts=1?, Playlists, About).
                val tabs =
                    buildList {
                        add(ChannelTabId.VIDEOS to ChannelTab(stringResource(R.string.channel_tab_videos), Icons.Outlined.SmartDisplay))
                        if (state.hasShorts) add(ChannelTabId.SHORTS to ChannelTab(stringResource(R.string.channel_tab_shorts), Icons.Outlined.WebStories))
                        add(ChannelTabId.PLAYLISTS to ChannelTab(stringResource(R.string.channel_tab_playlists), Icons.Filled.PlaylistPlay))
                        add(ChannelTabId.ABOUT to ChannelTab(stringResource(R.string.channel_tab_about), Icons.Outlined.Info))
                    }
                val tabShorts = tabs.indexOfFirst { it.first == ChannelTabId.SHORTS }
                val selectedTab = tabs.indexOfFirst { it.first == selectedTabId }.coerceAtLeast(0)
                fun selectTab(index: Int) {
                    val id = tabs.getOrNull(index)?.first ?: return
                    selectedTabId = id
                    when (id) {
                        ChannelTabId.PLAYLISTS -> viewModel.loadPlaylists()
                        ChannelTabId.SHORTS -> viewModel.loadShortsInitial()
                        else -> Unit
                    }
                }
                // The channel stopped reporting shorts while the Shorts tab
                // was selected: fall back to Videos instead of an empty tab.
                LaunchedEffect(state.hasShorts) {
                    if (!state.hasShorts && selectedTabId == ChannelTabId.SHORTS) {
                        selectedTabId = ChannelTabId.VIDEOS
                    }
                }
                Row(modifier = Modifier.fillMaxSize()) {
                    Column(
                        modifier =
                            Modifier
                                .weight(1f)
                                .fillMaxSize(),
                    ) {
                        PullToRefreshBox(
                            // Reuse the pull-to-refresh spinner as the loading indicator.
                            isRefreshing = state.isRefreshing,
                            state = refreshState,
                            onRefresh = { viewModel.refresh() },
                            modifier = Modifier.fillMaxSize(),
                            indicator = {
                                // State-driven indicator: drag ring while pulling,
                                // ContainedLoadingIndicator stuck at the threshold
                                // while refreshing, hidden when idle.
                                PullToRefreshDefaults.LoadingIndicator(
                                    state = refreshState,
                                    isRefreshing = state.isRefreshing,
                                    modifier = Modifier.align(Alignment.TopCenter),
                                )
                            },
                            content = {
                                Column(modifier = Modifier.fillMaxSize()) {
                                    if (isWide) {
                                        ChannelContent(
                                            state = state,
                                            selectedTab = selectedTab,
                                            tabShorts = tabShorts,
                                            isWide = true,
                                            gridColumns = gridColumns,
                                            onCardClick = onCardClick,
                                            onLoadMore = { viewModel.loadNextPage() },
                                            onShortsLoadMore = { viewModel.loadShortsNextPage() },
                                            onRetryContent = { viewModel.loadInitialContents() },
                                            onPlaylistsRetry = { viewModel.loadPlaylists(force = true) },
                                            onVideoLongClick = { optionsCard = it },
                                        )
                                    } else {
                                        TabRow(selectedTabIndex = selectedTab) {
                                            tabs.forEachIndexed { index, (_, tab) ->
                                                Tab(
                                                    selected = selectedTab == index,
                                                    onClick = { selectTab(index) },
                                                    text = { Text(tab.label) },
                                                )
                                            }
                                        }
                                        ChannelContent(
                                            state = state,
                                            selectedTab = selectedTab,
                                            tabShorts = tabShorts,
                                            isWide = false,
                                            gridColumns = gridColumns,
                                            onCardClick = onCardClick,
                                            onLoadMore = { viewModel.loadNextPage() },
                                            onShortsLoadMore = { viewModel.loadShortsNextPage() },
                                            onRetryContent = { viewModel.loadInitialContents() },
                                            onPlaylistsRetry = { viewModel.loadPlaylists(force = true) },
                                            onVideoLongClick = { optionsCard = it },
                                        )
                                    }
                                }
                            },
                        )
                    }

                    if (isWide) {
                        ChannelIconRail(
                            tabs = tabs.map { it.second },
                            selectedTab = selectedTab,
                        ) { index -> selectTab(index) }
                    }
                }
            }
        }
    }

    optionsCard?.let { card ->
        VideoOptionsSheetHost(
            video = card,
            onDismiss = { optionsCard = null },
            onPlay = { playerViewModel.play(card) },
            onGoToChannel = { navigator.navigateToChannel(it) },
        )
    }
}

private data class ChannelTab(
    val label: String,
    val icon: ImageVector,
)

/** Stable tab identity (indices shift with the capability-gated Shorts tab). */
private enum class ChannelTabId { VIDEOS, SHORTS, PLAYLISTS, ABOUT }

@Composable
private fun ChannelContent(
    state: ChannelViewModel.ChannelUiState.Loaded,
    selectedTab: Int,
    tabShorts: Int,
    isWide: Boolean,
    gridColumns: Int,
    onCardClick: (Card) -> Unit,
    onLoadMore: () -> Unit,
    onShortsLoadMore: () -> Unit,
    onRetryContent: () -> Unit,
    onPlaylistsRetry: () -> Unit,
    onVideoLongClick: (CoreVideoCard) -> Unit,
) {
    val watchStates by hiltViewModel<PlayerViewModel>().watchStates.collectAsState()
    // Indices shift when the Shorts tab is present:
    // Videos=0, [Shorts=1], Playlists, About.
    val tabPlaylists = if (state.hasShorts) 2 else 1
    val tabAbout = tabPlaylists + 1
    when (selectedTab) {
        tabAbout -> {
            // Same card treatment as the other tabs — consistency.
            ContentCard(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(Tokens.SpaceLg),
                ) {
                    state.channel.description?.let { description ->
                        Text(
                            text = description,
                            style = MaterialTheme.typography.bodyLarge,
                        )
                        Spacer(Modifier.height(Tokens.SpaceLg))
                    }
                    state.channel.links.forEach { (label, link) ->
                        Text(
                            text = "$label: $link",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        // ponytail: display-only links; no in-app browser seam
                                    },
                        )
                        Spacer(Modifier.height(Tokens.SpaceSm))
                    }
                }
            }
        }

        tabShorts -> {
            if (state.shortsCards.isEmpty()) {
                val shortsError = state.shortsError
                if (state.shortsLoading) {
                    LoadingState()
                } else if (shortsError != null) {
                    ErrorState(
                        message = shortsError,
                        onRetry = { onShortsLoadMore() },
                    )
                } else {
                    // Empty state: a placeholder in the real shorts card's shape.
                    ChannelEmptyState {
                        ShortsEmptyCard(message = stringResource(R.string.channel_empty_shorts))
                    }
                }
            } else if (isWide) {
                ContentCard(modifier = Modifier.fillMaxSize()) {
                    WideVideoGrid(
                    items = state.shortsCards,
                    hasMore = state.shortsHasMore,
                    columns = gridColumns,
                    onCardClick = onCardClick,
                    onLoadMore = onShortsLoadMore,
                    onVideoLongClick = onVideoLongClick,
                    isShorts = true,
                    )
                }
            } else {
                ContentCard(modifier = Modifier.fillMaxSize()) {
                    VideoContainer(
                    items = state.shortsCards,
                    layout = ContainerLayout.List,
                    isLoading = false,
                    hasMorePages = state.shortsHasMore,
                    onCardClick = onCardClick,
                    onLoadMore = onShortsLoadMore,
                ) { card ->
                    if (card is CoreVideoCard) {
                        VideoCardShorts(
                            card = card,
                            onClick = { onCardClick(card) },
                            onLongClick = { onVideoLongClick(card) },
                            watchProgress = watchStates[card.url]?.takeIf { !it.isWatched }?.progress,
                            isWatched = watchStates[card.url]?.isWatched ?: false,
                        )
                    } else {
                        Box(Modifier.height(1.dp))
                    }
                }
                }
            }
        }

        tabPlaylists -> {
            if (state.playlists.isEmpty()) {
                val playlistsError = state.playlistsError
                if (state.playlistsLoading) {
                    // Playlists load lazily on first tab selection — spinner
                    // while the load is in flight, so the placeholder below
                    // only appears for a genuinely empty channel.
                    LoadingState()
                } else if (playlistsError != null) {
                    ErrorState(
                        message = playlistsError,
                        onRetry = { onPlaylistsRetry() },
                    )
                } else {
                    // Empty state: a placeholder card in the real playlist
                    // card's shape, on the same panel real content would sit
                    // on.
                    ChannelEmptyState {
                        ChannelEmptyCard(
                            icon = Icons.Filled.PlaylistPlay,
                            message = stringResource(R.string.channel_empty_playlists),
                            coverRatio = 16f / 9f,
                        )
                    }
                }
            } else {
                ContentCard(modifier = Modifier.fillMaxSize()) {
                    VideoContainer(
                    items = state.playlists,
                    layout = if (isWide) ContainerLayout.Grid(gridColumns) else ContainerLayout.List,
                    isLoading = false,
                    hasMorePages = false,
                    onCardClick = onCardClick,
                    onLoadMore = {},
                ) { card ->
                    if (card is PlaylistCard) {
                        PlaylistCardView(
                            card = card,
                            onClick = { onCardClick(card) },
                        )
                    } else {
                        Box(Modifier.height(1.dp))
                    }
                }
                }
            }
        }

        else -> {
            if (state.cards.isEmpty()) {
                val contentError = state.contentError
                if (state.contentLoading) {
                    //Initial load or retry in flight — spinner takes priority
                    //over a stale error so the retry press has feedback.
                    LoadingState()
                } else if (contentError != null) {
                    ErrorState(
                        message = contentError,
                        onRetry = { onRetryContent() },
                    )
                } else {
                    // Empty state: a placeholder card in the real video card's
                    // shape, on the same panel real content would sit on.
                    ChannelEmptyState {
                        ChannelEmptyCard(
                            icon = Icons.Filled.VideoCall,
                            message = stringResource(R.string.channel_empty_videos),
                            coverRatio = 16f / 9f,
                        )
                    }
                }
            } else if (isWide) {
                ContentCard(modifier = Modifier.fillMaxSize()) {
                    WideVideoGrid(
                    items = state.cards,
                    hasMore = state.hasMore,
                    columns = gridColumns,
                    onCardClick = onCardClick,
                    onLoadMore = onLoadMore,
                    onVideoLongClick = onVideoLongClick,
                    )
                }
            } else {
                ContentCard(modifier = Modifier.fillMaxSize()) {
                    VideoContainer(
                    items = state.cards,
                    layout = ContainerLayout.List,
                    isLoading = false,
                    hasMorePages = state.hasMore,
                    onCardClick = onCardClick,
                    onLoadMore = onLoadMore,
                ) { card ->
                    if (card is CoreVideoCard) {
                        VideoCard(
                            card = card,
                            onClick = { onCardClick(card) },
                            onLongClick = { onVideoLongClick(card) },
                            watchProgress = watchStates[card.url]?.takeIf { !it.isWatched }?.progress,
                            isWatched = watchStates[card.url]?.isWatched ?: false,
                        )
                    } else {
                        Box(Modifier.height(1.dp))
                    }
                }
                }
            }
        }
    }
}

/**
 * Panel wrapper for a channel tab's empty state: the same [ContentCard] +
 * inset a loaded tab uses, so a placeholder card sits where the first real
 * card would.
 */
@Composable
private fun ChannelEmptyState(
    content: @Composable () -> Unit,
) {
    ContentCard(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize().padding(ContentCardInnerGap())) {
            content()
        }
    }
}

/**
 * Empty-state placeholder card mirroring the real card shape: an
 * aspect-ratio cover with a centered icon, one text line below. No fixed
 * heights — width + aspect ratio + reserved text line size the card, so it
 * lines up like the real cards (the library "All" card technique).
 */
@Composable
private fun ChannelEmptyCard(
    icon: ImageVector,
    message: String,
    coverRatio: Float,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(BluejayTokens().radius.sm),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        colors =
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface,
            ),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .aspectRatio(coverRatio)
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(32.dp),
                )
            }
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth().padding(Tokens.SpaceMd),
            )
        }
    }
}

/**
 * Empty-state placeholder mirroring [VideoCardShorts]: a fixed-height 9:16
 * cover on the left and the message in the text column to its right — the
 * same skeleton as a real shorts card.
 */
@Composable
private fun ShortsEmptyCard(
    message: String,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(BluejayTokens().radius.sm),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        colors =
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface,
            ),
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(Tokens.SpaceSm)) {
            Box(
                modifier =
                    Modifier
                        .height(120.dp)
                        .aspectRatio(9f / 16f)
                        .clip(RoundedCornerShape(BluejayTokens().radius.sm))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.ShortText,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(28.dp),
                )
            }
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier =
                    Modifier
                        .weight(1f)
                        .padding(start = Tokens.SpaceMd)
                        .align(Alignment.CenterVertically),
            )
        }
    }
}

/** Wide-mode videos: card rows in a single LazyColumn. */
@Composable
private fun WideVideoGrid(
    items: List<Card>,
    hasMore: Boolean,
    columns: Int,
    onCardClick: (Card) -> Unit,
    onLoadMore: () -> Unit,
    onVideoLongClick: (CoreVideoCard) -> Unit,
    isShorts: Boolean = false,
) {
    val listState = rememberLazyListState()
    val rows = remember(items, columns) { items.chunked(columns) }
    BottomLoadMoreBox(
        isLoading = false,
        hasMorePages = hasMore,
        onLoadMore = onLoadMore,
        atEnd = { !listState.canScrollForward },
        modifier = Modifier.fillMaxSize(),
    ) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        state = listState,
        contentPadding = PaddingValues(ContentCardInnerGap()),
        verticalArrangement = Arrangement.spacedBy(Tokens.SpaceMd),
    ) {
        items(
            rows,
            key = { row -> row.joinToString("|") { it.id } },
        ) { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Tokens.SpaceMd),
            ) {
                WideVideoCell(
                    card = row[0],
                    modifier = Modifier.weight(1f),
                    onCardClick = onCardClick,
                    onVideoLongClick = onVideoLongClick,
                    isShorts = isShorts,
                )
                if (row.size > 1) {
                    WideVideoCell(
                        card = row[1],
                        modifier = Modifier.weight(1f),
                        onCardClick = onCardClick,
                        onVideoLongClick = onVideoLongClick,
                        isShorts = isShorts,
                    )
                }
                // ponytail: unrolled for the 2-4 setting values; composable calls
                // can't run in a loop lambda, so no per-column helper
                if (row.size > 2) {
                    WideVideoCell(
                        card = row[2],
                        modifier = Modifier.weight(1f),
                        onCardClick = onCardClick,
                        onVideoLongClick = onVideoLongClick,
                        isShorts = isShorts,
                    )
                }
                if (row.size > 3) {
                    WideVideoCell(
                        card = row[3],
                        modifier = Modifier.weight(1f),
                        onCardClick = onCardClick,
                        onVideoLongClick = onVideoLongClick,
                        isShorts = isShorts,
                    )
                }
                if (row.size == 1) {
                    Box(Modifier.weight(1f))
                }
            }
        }
    }
    }
}

@Composable
private fun WideVideoCell(
    card: Card,
    modifier: Modifier = Modifier,
    onCardClick: (Card) -> Unit,
    onVideoLongClick: (CoreVideoCard) -> Unit,
    isShorts: Boolean = false,
) {
    val watchStates by androidx.hilt.navigation.compose.hiltViewModel<PlayerViewModel>().watchStates.collectAsState()
    Box(modifier) {
        if (card is CoreVideoCard) {
            if (isShorts) {
                VideoCardShorts(
                    card = card,
                    onClick = { onCardClick(card) },
                    onLongClick = { onVideoLongClick(card) },
                    watchProgress = watchStates[card.url]?.takeIf { !it.isWatched }?.progress,
                    isWatched = watchStates[card.url]?.isWatched ?: false,
                )
            } else {
                VideoCard(
                    card = card,
                    onClick = { onCardClick(card) },
                    onLongClick = { onVideoLongClick(card) },
                    watchProgress = watchStates[card.url]?.takeIf { !it.isWatched }?.progress,
                    isWatched = watchStates[card.url]?.isWatched ?: false,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ChannelIconRail(
    tabs: List<ChannelTab>,
    selectedTab: Int,
    onSelect: (Int) -> Unit,
) {
    // Sidebar rail: the buttons form a vertical button group
    // (VerticalButtonGroupSample shape language) at their natural height —
    // the group occupies only what it needs, top-aligned. Unlike the sample's
    // connected -6dp overlap, the buttons are spaced Tokens.SpaceXs apart so
    // they never overlap. No rail background: the page background shows
    // through.
    Column(
        modifier =
            Modifier
                .width(80.dp)
                .fillMaxSize()
                .padding(horizontal = 6.dp, vertical = Tokens.SpaceMd),
        verticalArrangement = Arrangement.spacedBy(Tokens.SpaceXs),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        tabs.forEachIndexed { index, tab ->
            val shape =
                when (index) {
                    0 ->
                        (ButtonGroupDefaults.connectedMiddleButtonShapes().shape
                                as RoundedCornerShape)
                            .copy(topStart = CornerSize(100), topEnd = CornerSize(100))
                    tabs.lastIndex ->
                        (ButtonGroupDefaults.connectedMiddleButtonShapes().shape
                                as RoundedCornerShape)
                            .copy(bottomStart = CornerSize(100), bottomEnd = CornerSize(100))
                    else -> ButtonGroupDefaults.connectedMiddleButtonShapes().shape
                }
            ToggleButton(
                checked = selectedTab == index,
                onCheckedChange = { onSelect(index) },
                shapes =
                    ToggleButtonShapes(
                        shape = shape,
                        pressedShape = ToggleButtonDefaults.pressedShape,
                        checkedShape = ButtonGroupDefaults.connectedButtonCheckedShape,
                    ),
                // The default small-button padding (16 dp each side) leaves
                // only 32 dp for the label on a 64 dp button and clips
                // "Shorts"/"Playlists". Tighten the horizontal padding to
                // Tokens.SpaceXs (48 dp of label width); keep the 10 dp
                // vertical so the button height is unchanged.
                contentPadding =
                    PaddingValues(horizontal = Tokens.SpaceXs, vertical = 10.dp),
                // Natural height (no weight): the group occupies only the
                // vertical space it needs instead of stretching to fill.
                modifier =
                    Modifier
                        .width(64.dp)
                        .semantics { role = Role.RadioButton },
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = tab.label,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.height(Tokens.SpaceXxs))
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

/**
 * The channel cover shown as the top-bar background. The image is fit (never
 * cropped) and centered; left/right gradients fade the image's real edges into
 * the page background. The fitted bounds are computed from the image's
 * intrinsic size (Coil reports it on success) so the gradients sit on the
 * image's edges, not the box's.
 */
@Composable
private fun ChannelBannerCover(bannerUrl: String, modifier: Modifier = Modifier) {
    val edge = MaterialTheme.colorScheme.surface
    var imgW by remember { mutableStateOf(0) }
    var imgH by remember { mutableStateOf(0) }
    val iw = imgW
    val ih = imgH

    Box(
        modifier =
            modifier.drawWithContent {
                drawContent()
                if (iw > 0 && ih > 0) {
                    val scale = minOf(size.width / iw.toFloat(), size.height / ih.toFloat())
                    val rw = (iw * scale).toInt()
                    val rh = (ih * scale).toInt()
                    val rx = (size.width - rw) / 2
                    val ry = (size.height - rh) / 2
                    val fadeW = (rw * 0.18f).toInt().coerceAtLeast(2)
                    if (rw > fadeW * 2) {
                        drawRect(
                            brush =
                                Brush.horizontalGradient(
                                    listOf(edge, edge.copy(alpha = 0f)),
                                    startX = rx.toFloat(),
                                    endX = (rx + fadeW).toFloat(),
                                ),
                            topLeft = Offset(rx.toFloat(), ry.toFloat()),
                            size = Size(fadeW.toFloat(), rh.toFloat()),
                        )
                        drawRect(
                            brush =
                                Brush.horizontalGradient(
                                    listOf(edge.copy(alpha = 0f), edge),
                                    startX = (rx + rw - fadeW).toFloat(),
                                    endX = (rx + rw).toFloat(),
                                ),
                            topLeft = Offset((rx + rw - fadeW).toFloat(), ry.toFloat()),
                            size = Size(fadeW.toFloat(), rh.toFloat()),
                        )
                    }
                }
            },
    ) {
        AsyncImage(
            url = bannerUrl,
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Fit,
            onIntrinsicSize = { w, h ->
                imgW = w
                imgH = h
            },
        )
    }
}

private fun formatSubscribers(count: Long): String = NumberFormat.getInstance().format(count)
