package com.tsutsen.platformplayer.core.designsystem.component

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import com.tsutsen.platformplayer.core.designsystem.icon.Download
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroupMenuState
import androidx.compose.material3.ButtonShapes
import androidx.compose.material3.CheckableDropdownMenuItem
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuGroup
import androidx.compose.material3.DropdownMenuPopup
import androidx.compose.material3.ExperimentalMaterial3Api
import com.tsutsen.platformplayer.core.designsystem.icon.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.ToggleButtonShapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.tsutsen.platformplayer.core.designsystem.theme.BluejayTokens
import com.tsutsen.platformplayer.core.designsystem.theme.SurfaceKeys
import com.tsutsen.platformplayer.core.designsystem.theme.surfaceOutline
import com.tsutsen.platformplayer.core.designsystem.theme.surfaceTexture
import com.tsutsen.platformplayer.core.designsystem.theme.surfaceSkin
import com.tsutsen.platformplayer.core.designsystem.theme.LocalSemanticColors
import com.tsutsen.platformplayer.core.designsystem.theme.Tokens
import com.tsutsen.platformplayer.core.designsystem.theme.spatialSpec
import com.tsutsen.platformplayer.core.model.DownloadButtonState
import com.tsutsen.platformplayer.core.model.DownloadQuality
import com.tsutsen.platformplayer.core.model.PlaylistOption
import com.tsutsen.platformplayer.core.ui.R
import com.tsutsen.platformplayer.core.ui.RelativeTime

/**
 * Long-press options for a video card.
 *
 * Leaf component: receives state (saved flags, playlists, video metadata)
 * and action lambdas; the screen wires them to PlayerViewModel / DAOs /
 * Navigator. "Play next" / "Add to queue" intentionally absent until the
 * player queue exists (PlayerViewModel still has TODOs for queue
 * navigation).
 *
 * Layout: title + metadata row (views • duration • posted), then a grid of
 * action tiles (3 columns) so all actions fit without scrolling. The
 * "Add to playlist" tile toggles the playlist picker section.
 *
 * Share (Intent.ACTION_SEND) is handled internally so every call site gets
 * identical behaviour.
 */
@Composable
fun VideoOptionsSheet(
    url: String,
    onDismiss: () -> Unit,
    onPlay: () -> Unit,
    onGoToChannel: (String) -> Unit,
    onToggleWatchLater: () -> Unit,
    onToggleLiked: () -> Unit,
    onToggleFavourite: () -> Unit,
    onDownload: () -> Unit,
    // Starts a download at the picked quality (the segmented control in
    // the [DownloadSection]); null = segments fall back to [onDownload].
    onDownloadWithQuality: ((DownloadQuality) -> Unit)? = null,
    onAddToPlaylist: (Long?) -> Unit,
    onAddToQueue: () -> Unit = {},
    // Non-null = show the "Watched" tile: a state toggle like Like /
    // Favourite — marks the video fully watched in the history, or clears
    // that progress when [isWatched] is already true (the sheet stays open
    // either way, it's not destructive).
    onToggleWatched: (() -> Unit)? = null,
    // Drives the Watched tile: filled/selected "Watched" when the video is
    // fully watched, outlined "Mark as watched" otherwise.
    isWatched: Boolean = false,
    // Non-null = show the "Hide"/"Unhide" tile: adds or removes the video's
    // url from the persisted hidden set (filtered out of the home feed).
    // Danger tone only while hidden. The sheet stays open so both directions
    // are one tap away. When a creator callback is present, the tile also
    // carries an arrow submenu (see below).
    onHideVideo: (() -> Unit)? = null,
    // Drives the Hide tile's label: "Hide" when not hidden, "Unhide" when it
    // is already in the hidden set.
    isHidden: Boolean = false,
    // Arrow submenu next to the Hide tile, keyed by the video's authorUrl:
    // "Show less from this creator" sinks the creator's cards to the end of
    // the feed, "Don't show this creator" filters them out of it. Null =
    // the option is omitted (and the arrow itself is hidden when both are
    // null). Picking an option closes the menu only — the sheet stays open.
    onDownrankCreator: (() -> Unit)? = null,
    onHideCreator: (() -> Unit)? = null,
    isCreatorDownranked: Boolean = false,
    isCreatorHidden: Boolean = false,
    // Queue state: the tile becomes a highlighted "Remove from queue" when
    // the video is already queued, and a dimmed "Now playing" when it is
    // the current video.
    isInQueue: Boolean = false,
    isCurrentlyPlaying: Boolean = false,
    onRemoveFromQueue: () -> Unit = {},
    downloadState: DownloadButtonState = DownloadButtonState.Idle,
    isWatchLaterSaved: Boolean = false,
    isLikedSaved: Boolean = false,
    isFavouriteSaved: Boolean = false,
    playlists: List<PlaylistOption> = emptyList(),
    authorUrl: String? = null,
    title: String? = null,
    durationMs: Long? = null,
    viewCount: Long? = null,
    publishedAt: Long? = null,
    // Playlists already containing this video — their boxes start checked.
    containedPlaylistIds: Set<Long> = emptySet(),
    // Auto-commit: checked = add the video, unchecked = remove it.
    onTogglePlaylist: (Long, Boolean) -> Unit = { _, _ -> },
    // false (default): modal material3 ModalBottomSheet (main app).
    // true: render the body bare — the host wraps it in its own sheet chrome
    // (the second screen uses a material3 BottomSheetScaffold, which cannot
    // host a Popup-based modal sheet).
    embedded: Boolean = false,
) {
    val context = LocalContext.current
    var showPlaylists by remember { mutableStateOf(false) }
    // Arrow submenu next to the Hide tile (creator-level hide options).
    var hideMenuExpanded by remember { mutableStateOf(false) }
    // Snapshot of the (recency-sorted) list taken when the section opens.
    // The live list re-sorts on every add/remove (updatedAt bump), which
    // made rows jump under the finger while a box was being checked. Pin
    // the order while the section is open; re-snapshot on each open.
    var pinnedPlaylists by remember { mutableStateOf<List<PlaylistOption>?>(null) }
    // Local mirror of the contained set, seeded on open and updated
    // optimistically on tap: the box flips in the same frame as the tap
    // (a live-DB-only bind lags a frame behind the re-flow, reading as
    // "nothing happens"), while the add/remove persists in the background.
    var checkedIds by remember { mutableStateOf<Set<Long>>(emptySet()) }

    val body: @Composable () -> Unit = {
        val shareChooserTitle = stringResource(R.string.video_share_chooser_title)
        // Header: title, then the metadata row underneath (title and stats
        // never fit on one line at phone widths).
        val stats =
            buildList {
                viewCount?.takeIf { it > 0 }?.let { add(stringResource(R.string.video_views_count, formatViewCount(it))) }
                durationMs?.takeIf { it > 0 }?.let { add(formatDuration(it)) }
                publishedAt?.let { add(RelativeTime.format(it)) }
            }
        if (title != null || stats.isNotEmpty()) {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
                if (title != null) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (stats.isNotEmpty()) {
                    Text(
                        text = stats.joinToString(" • "),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                }
            }
        }

        // The Hide entry, kept as a reference so its grid slot can render as
        // tile + arrow submenu (see renderTile below).
        val hideTile =
            onHideVideo?.let { onHide ->
                OptionTile(
                    label = if (isHidden) stringResource(R.string.video_unhide) else stringResource(R.string.video_hide),
                    icon = Icons.Filled.VisibilityOff,
                    // Danger only while the hide is active; a plain "Hide"
                    // is not destructive yet. No onDismiss — it's a toggle,
                    // so the sheet stays open (a tap can immediately undo it).
                    tone = if (isHidden) TileTone.Danger else TileTone.Default,
                    onClick = onHide,
                )
            }
        // Action tiles: 3 columns, unrolled rows (8 base tiles + optional
        // channel/hide/history tiles).
        val tiles =
            buildList {
                add(
                    OptionTile(
                        label = stringResource(R.string.video_play),
                        icon = Icons.Filled.PlayArrow,
                        onClick = {
                            onPlay()
                            onDismiss()
                        },
                    ),
                )
                add(
                    OptionTile(
                        label = stringResource(R.string.video_watch_later),
                        icon = Icons.Filled.History,
                        selected = isWatchLaterSaved,
                        onClick = onToggleWatchLater,
                    ),
                )
                add(
                    OptionTile(
                        label = stringResource(R.string.video_like),
                        icon = if (isLikedSaved) Icons.Filled.ThumbUp else Icons.Outlined.ThumbUp,
                        selected = isLikedSaved,
                        onClick = onToggleLiked,
                    ),
                )
                add(
                    OptionTile(
                        label = stringResource(R.string.video_favourite),
                        icon = if (isFavouriteSaved) Icons.Filled.Star else Icons.Filled.StarBorder,
                        selected = isFavouriteSaved,
                        onClick = onToggleFavourite,
                    ),
                )
                onToggleWatched?.let { onToggle ->
                    add(
                        OptionTile(
                            label = if (isWatched) stringResource(R.string.video_watched) else stringResource(R.string.video_mark_watched),
                            icon = if (isWatched) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle,
                            selected = isWatched,
                            onClick = onToggle,
                        ),
                    )
                }
                add(
                    OptionTile(
                        label = stringResource(R.string.video_add_to_playlist),
                        icon = Icons.Filled.HistoryEdu,
                        selected = showPlaylists,
                        onClick = {
                            if (showPlaylists) {
                                showPlaylists = false
                                pinnedPlaylists = null
                            } else {
                                pinnedPlaylists = playlists
                                checkedIds = containedPlaylistIds
                                showPlaylists = true
                            }
                        },
                    ),
                )
                add(
                    OptionTile(
                        label =
                            when {
                                isCurrentlyPlaying -> stringResource(R.string.video_now_playing)
                                isInQueue -> stringResource(R.string.video_remove_from_queue)
                                else -> stringResource(R.string.video_add_to_queue)
                            },
                        icon = Icons.Filled.QueueMusic,
                        tone =
                            if (isInQueue) TileTone.Danger else TileTone.Default,
                        disabled = isCurrentlyPlaying,
                        onClick = {
                            if (isInQueue) onRemoveFromQueue() else onAddToQueue()
                        },
                    ),
                )
                add(
                    OptionTile(
                        label = stringResource(R.string.video_share),
                        icon = Icons.Filled.Share,
                        onClick = {
                            val intent =
                                Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, url)
                                }
                            context.startActivity(
                                Intent.createChooser(intent, shareChooserTitle),
                            )
                            // No onDismiss: the system share sheet opens on top;
                            // keep the options sheet open underneath.
                        },
                    ),
                )
                authorUrl?.let {
                    add(
                        OptionTile(
                            label = stringResource(R.string.video_go_to_channel),
                            icon = Icons.Filled.Public,
                            onClick = {
                                onGoToChannel(it)
                                onDismiss()
                            },
                        ),
                    )
                }
                hideTile?.let { add(it) }
            }
        // Grid slot renderer: the Hide tile carries the arrow submenu when
        // creator options exist; every other tile renders as-is.
        val renderTile: @Composable (OptionTile, Modifier) -> Unit = { tile, modifier ->
            if (onHideVideo != null && tile === hideTile &&
                (onDownrankCreator != null || onHideCreator != null)
            ) {
                HideTileGroup(
                    tile = tile,
                    expanded = hideMenuExpanded,
                    onExpandedChange = { hideMenuExpanded = it },
                    isHidden = isHidden,
                    isCreatorDownranked = isCreatorDownranked,
                    isCreatorHidden = isCreatorHidden,
                    onHideVideo = onHideVideo,
                    onDownrankCreator = onDownrankCreator,
                    onHideCreator = onHideCreator,
                    modifier = modifier,
                )
            } else {
                OptionTileView(tile = tile, modifier = modifier)
            }
        }
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
        ) {
            optionTileRow(tiles, 0, renderTile)
            optionTileRow(tiles, 3, renderTile)
            // Tail rows (3 tiles per row) from index 6; the download group
            // fills the free slots of the last tail row and matches the
            // tiles' height, so it reads as part of the grid instead of a
            // lone row underneath. A full tail (or no tail) gives the group
            // a row of its own.
            // The group sits in the same slot a tile occupies: the tile's
            // outer gap around it, and an explicit tile-stack height — the
            // expressive M3 Button's max intrinsic overshoots its content by
            // a few dp, so deriving the height through IntrinsicSize made the
            // group measure ~3dp taller than the tiles in the same row.
            val downloadGroup: @Composable (Modifier) -> Unit = { modifier ->
                Box(
                    modifier =
                        modifier
                            .padding(Tokens.SpaceXs)
                            .height(optionTileStackHeight()),
                ) {
                    DownloadSection(
                        state = downloadState,
                        onDownload = onDownload,
                        onDownloadWithQuality = onDownloadWithQuality,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
            var index = 6
            var downloadWeight = 0f
            while (index < tiles.size) {
                val slots = minOf(3, tiles.size - index)
                val isLastRow = index + slots >= tiles.size
                Row(modifier = Modifier.fillMaxWidth()) {
                    for (i in 0 until slots) {
                        renderTile(tiles[index + i], Modifier.weight(1f))
                    }
                    if (isLastRow && slots < 3) {
                        downloadWeight = 3f - slots
                        downloadGroup(Modifier.weight(downloadWeight))
                    }
                }
                index += slots
            }
            if (downloadWeight == 0f) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    downloadGroup(Modifier.weight(3f))
                }
            }
        }

        // Playlist picker: revealed by the "Add to playlist" tile. Toggles
        // auto-commit — checking a box adds the video, unchecking removes
        // it (the contained set is live, so the boxes stay in sync).
        AnimatedVisibility(
            visible = showPlaylists,
            enter = expandVertically(clip = true) + fadeIn(),
            exit = shrinkVertically(clip = true) + fadeOut(),
        ) {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 8.dp),
            ) {
                Text(
                    text = stringResource(R.string.video_add_this_item),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(bottom = 8.dp),
                )
                (pinnedPlaylists ?: playlists).forEach { playlist ->
                    playlistCheckRow(
                        label = playlist.name,
                        checked = playlist.id in checkedIds,
                        onCheckedChange = { checked ->
                            checkedIds =
                                if (checked) {
                                    checkedIds + playlist.id
                                } else {
                                    checkedIds - playlist.id
                                }
                            onTogglePlaylist(playlist.id, checked)
                        },
                    )
                }
                newPlaylistRow {
                    // No onDismiss here: the host shows a create dialog on
                    // top of this sheet. Dismissing first would unmount the
                    // dialog.
                    onAddToPlaylist(null)
                }
            }
        }
    }
    if (embedded) {
        body()
    } else {
        BluejayModalBottomSheet(onDismiss = onDismiss, content = body)
    }
}

@Composable
private fun optionTileRow(
    tiles: List<OptionTile>,
    start: Int,
    renderTile: @Composable (OptionTile, Modifier) -> Unit = { tile, modifier ->
        OptionTileView(tile = tile, modifier = modifier)
    },
) {
    if (start >= tiles.size) return
    Row(modifier = Modifier.fillMaxWidth()) {
        renderTile(tiles[start], Modifier.weight(1f))
        if (start + 1 < tiles.size) {
            renderTile(tiles[start + 1], Modifier.weight(1f))
        }
        if (start + 2 < tiles.size) {
            renderTile(tiles[start + 2], Modifier.weight(1f))
        }
    }
}

/**
 * The Hide grid slot as one connected group: the Hide/Unhide tile (leading
 * segment) plus a trailing arrow toggle anchoring the creator-level submenu —
 * the same ButtonGroup pattern as the download quality chevron
 * ([downloadQualityItem]). Picking an option invokes its callback and closes
 * the menu only; the sheet itself stays open.
 */
@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun HideTileGroup(
    tile: OptionTile,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    isHidden: Boolean,
    isCreatorDownranked: Boolean,
    isCreatorHidden: Boolean,
    onHideVideo: () -> Unit,
    onDownrankCreator: (() -> Unit)?,
    onHideCreator: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val radius = BluejayTokens().radius
    val shapes = tileFlowGroupShapes(GroupPosition.Last, radius)
    // Same container recipe as the download group (Box padding SpaceXs,
    // IntrinsicSize.Min) and no self-padding on the leading tile, so the Hide
    // split button measures exactly like the Download one: same segment
    // heights, same seam gap (only the Row's spacedBy).
    Box(
        modifier =
            modifier
                .padding(Tokens.SpaceXs)
                .height(IntrinsicSize.Min),
    ) {
        // Plain Row, not ButtonGroup: with a weighted leading tile, ButtonGroup
        // measures the fixed-width arrow at 0 width in beta02 (it renders ~1px).
        // height(IntrinsicSize.Max) makes the arrow stretch to the tile's height.
        Row(
            modifier = Modifier.fillMaxSize().height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(Tokens.SpaceXs),
        ) {
        OptionTileView(
            tile = tile,
            modifier = Modifier.weight(1f),
            connection = TileConnection.ConnectedLeading,
            outerHPadding = 0.dp,
            outerVPadding = 0.dp,
        )
        SplitArrowToggle(
            expanded = expanded,
            onExpandedChange = onExpandedChange,
            width = Tokens.IconMd + Tokens.SpaceMd * 2,
            shapes = shapes,
            contentDescription = stringResource(R.string.video_more_hide_options),
        ) {
            DropdownMenuGroup(shapes = MenuDefaults.groupShape(0, 1)) {
                        MenuDefaults.DropdownMenuGroupLabel { Text(stringResource(R.string.video_hide_options)) }
                        val count =
                            1 + (if (onDownrankCreator != null) 1 else 0) +
                                (if (onHideCreator != null) 1 else 0)
                        var index = 0
                        CheckableDropdownMenuItem(
                            checked = isHidden,
                            onCheckedChange = {
                                onHideVideo()
                                onExpandedChange(false)
                            },
                            text = { Text(stringResource(R.string.video_dont_show_video)) },
                            shapes = MenuDefaults.itemShape(index++, count),
                            checkedLeadingIcon = {
                                Icon(Icons.Filled.Check, contentDescription = null)
                            },
                        )
                        onDownrankCreator?.let { onDownrank ->
                            CheckableDropdownMenuItem(
                                checked = isCreatorDownranked,
                                onCheckedChange = {
                                    onDownrank()
                                    onExpandedChange(false)
                                },
                                text = { Text(stringResource(R.string.video_show_less_creator)) },
                                shapes = MenuDefaults.itemShape(index++, count),
                                checkedLeadingIcon = {
                                    Icon(Icons.Filled.Check, contentDescription = null)
                                },
                            )
                        }
                        onHideCreator?.let { onHide ->
                            CheckableDropdownMenuItem(
                                checked = isCreatorHidden,
                                onCheckedChange = {
                                    onHide()
                                    onExpandedChange(false)
                                },
                                text = { Text(stringResource(R.string.video_dont_show_creator)) },
                                shapes = MenuDefaults.itemShape(index++, count),
                                checkedLeadingIcon = {
                                    Icon(Icons.Filled.Check, contentDescription = null)
                                },
                            )
                        }
            }
        }
        }
    }
}

/**
 * The trailing arrow segment of a split button (Hide group, download quality
 * group): one ToggleButton with the group's Last corner shapes, stretched to
 * the row height, anchoring a dropdown menu. Shared so both split buttons
 * render the arrow segment identically.
 */
@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun SplitArrowToggle(
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    width: Dp,
    enabled: Boolean = true,
    shapes: GroupCornerShapes,
    contentDescription: String,
    interactionSource: MutableInteractionSource? = null,
    menu: @Composable () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val pressed by (interactionSource ?: remember { MutableInteractionSource() }).collectIsPressedAsState()
    val pressScale by
        animateFloatAsState(
            targetValue = if (pressed && enabled) 1.04f else 1f,
            animationSpec = spatialSpec<Float>(),
            label = "arrow-press-scale",
        )
    Box(modifier = Modifier.fillMaxHeight()) {
        ToggleButton(
            checked = expanded,
            enabled = enabled,
            onCheckedChange = { onExpandedChange(it) },
            shapes =
                ToggleButtonShapes(
                    shapes.shape,
                    shapes.pressedShape,
                    shapes.checkedShape,
                ),
            modifier =
                Modifier
                    .fillMaxHeight()
                    .width(width)
                    .clip(shapes.shape)
                    .scale(pressScale),
            contentPadding = PaddingValues(all = Tokens.SpaceMd),
            colors =
                ToggleButtonDefaults.colors(
                    containerColor = scheme.surfaceContainer,
                    contentColor = scheme.onSurfaceVariant,
                    checkedContainerColor = scheme.primaryContainer,
                    checkedContentColor = scheme.onPrimaryContainer,
                ),
            interactionSource = interactionSource,
        ) {
            Icon(
                imageVector = Icons.Filled.ArrowDropDown,
                contentDescription = contentDescription,
                modifier = Modifier.size(Tokens.IconMd),
            )
        }
        DropdownMenuPopup(
            expanded = expanded,
            onDismissRequest = { onExpandedChange(false) },
            content = { menu() },
        )
    }
}

/**
 * Corner treatment for tiles joined into a connected group (the M3 split
 * button): [ConnectedLeading] squares the END (inner) corners, [ConnectedTrailing]
 * squares the START (inner) corners, so two tiles side by side read as one
 * component with a seam. Outer corners keep the full animated rounding.
 */
enum class TileConnection { Standalone, ConnectedLeading, ConnectedTrailing }

// Public: PlaylistOptionsSheet and the companion (second screen) activity
// reuse the same tile.
@Composable
fun OptionTileView(
    tile: OptionTile,
    modifier: Modifier = Modifier,
    // Null = default tint (selected-aware). Non-null overrides the icon
    // tint only (e.g. error color for a destructive action).
    iconTint: Color? = null,
    // false = icon only (e.g. the second screen's playback controls, where
    // the icon alone is self-evident).
    showLabel: Boolean = true,
    outerHPadding: Dp = Tokens.SpaceXs,
    outerVPadding: Dp = Tokens.SpaceXs,
    connection: TileConnection = TileConnection.Standalone,
) {
    val scheme = MaterialTheme.colorScheme
    val semantic = LocalSemanticColors.current
    val radius = BluejayTokens().radius
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val enabled = !tile.disabled
    val active = tile.progress != null || tile.indeterminate
    // `selected` (saved toggles) shares the highlight tone. Tone drives
    // the background/content: danger = M3 error*, warning = semantic
    // yellow, highlight = M3 primaryContainer.
    val highlighted = tile.selected || tile.tone == TileTone.Highlight
    // User tile skin (theme editor > Custom tab) overrides the tone color.
    val skin = surfaceSkin(SurfaceKeys.TILE)
    val skinBg = skin.color
    val skinText = skin.contentColor
    val (bg, content, iconColor) =
        when {
            tile.disabled -> {
                Triple(
                    scheme.surfaceContainer,
                    scheme.onSurface.copy(alpha = 0.4f),
                    scheme.onSurfaceVariant.copy(alpha = 0.4f),
                )
            }

            highlighted -> {
                Triple(scheme.primaryContainer, scheme.onPrimaryContainer, scheme.onPrimaryContainer)
            }

            tile.tone == TileTone.Danger -> {
                Triple(scheme.errorContainer, scheme.onErrorContainer, scheme.onErrorContainer)
            }

            tile.tone == TileTone.Warning -> {
                Triple(semantic.warning, semantic.onWarning, semantic.onWarning)
            }

            else -> {
                Triple(scheme.surfaceContainer, scheme.onSurface, scheme.onSurfaceVariant)
            }
        }
    // Expressive press, the M3 button rules: the container darkens by
    // overlaying 12% of its own content color (flips direction in dark
    // theme), the corners squish inward, and the whole tile scales — each
    // on its own animated track so state changes and presses compose.
    // Toggled (selected) tiles take the big corner rounding, so the state
    // reads in the shape as well as the color.
    val pressBg = lerp(bg, content, 0.12f)
    val scale by
        animateFloatAsState(
            targetValue = if (pressed && enabled) 1.04f else 1f,
            animationSpec = spatialSpec<Float>(),
            label = "tile-press-scale",
        )
    val cornerPx by
        animateFloatAsState(
            targetValue =
                when {
                    highlighted -> radius.lg.value
                    pressed && enabled -> radius.sm.value
                    else -> radius.md.value
                },
            animationSpec = spatialSpec<Float>(),
            label = "tile-corner",
        )
    // Clamped: the spring overshoots below 0 when the radius scale
    // collapses (rounding 0), and a negative corner is fatal.
    val cornerDp = cornerPx.coerceAtLeast(0f).dp
    val corner =
        when (connection) {
            TileConnection.Standalone -> RoundedCornerShape(cornerDp)

            // Inner (facing) corners keep the same small rounding as the
            // arrow's seam (tileFlowGroupShapes uses radius.sm) — a squared
            // 0 here made the arrow segment look different next to the tile.
            TileConnection.ConnectedLeading ->
                RoundedCornerShape(
                    topStart = cornerDp,
                    topEnd = radius.sm,
                    bottomEnd = radius.sm,
                    bottomStart = cornerDp,
                )

            TileConnection.ConnectedTrailing ->
                RoundedCornerShape(
                    topStart = radius.sm,
                    topEnd = cornerDp,
                    bottomEnd = cornerDp,
                    bottomStart = radius.sm,
                )
        }
    val bgAnim by
        animateColorAsState(
            targetValue = if (pressed && enabled) pressBg else (skinBg ?: bg),
            animationSpec = tileColorSpec,
            label = "tile-bg",
        )
    val contentAnim by
        animateColorAsState(skinText ?: content, animationSpec = tileColorSpec, label = "tile-content")
    val iconAnim by
        animateColorAsState(iconTint ?: (skinText ?: iconColor), animationSpec = tileColorSpec, label = "tile-icon")
    val click =
        if (tile.onLongClick != null) {
            Modifier.combinedClickable(
                enabled = enabled,
                onClick = tile.onClick,
                interactionSource = interactionSource,
                onLongClick = {
                    tile.onLongClick?.invoke()
                    true
                },
            )
        } else {
            Modifier.clickable(
                enabled = enabled,
                onClick = tile.onClick,
                interactionSource = interactionSource,
            )
        }
    Column(
        modifier =
            modifier
                .padding(vertical = outerVPadding, horizontal = outerHPadding)
                .scale(scale)
                .clip(corner)
                .background(bgAnim)
                .surfaceTexture(SurfaceKeys.TILE)
                .surfaceOutline(SurfaceKeys.TILE, corner)
                .then(click)
                .padding(vertical = Tokens.SpaceMd),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = tile.icon,
            contentDescription = null,
            modifier = Modifier.size(Tokens.IconMd),
            tint = iconAnim,
        )
        if (showLabel) {
            Spacer(modifier = Modifier.height(Tokens.SpaceSm))
            Text(
                text = tile.label,
                style = MaterialTheme.typography.labelSmall,
                color = contentAnim,
                // No maxLines: labels like "Add to playlist" were cut off in
                // narrow sheets — let them wrap.
                textAlign = TextAlign.Center,
            )
        }
        if (active) {
            val barModifier =
                Modifier
                    .fillMaxWidth()
                    .padding(start = 10.dp, end = 10.dp, top = 8.dp)
                    .height(3.dp)
            val progress = tile.progress
            if (progress != null) {
                LinearProgressIndicator(
                    progress = { progress.coerceIn(0f, 1f) },
                    color = contentAnim,
                    modifier = barModifier,
                )
            } else {
                // no progress lambda = indeterminate bar ("Starting...")
                LinearProgressIndicator(color = contentAnim, modifier = barModifier)
            }
        }
    }
}

@Composable
private fun playlistCheckRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    playlistRow(label, onClick = { onCheckedChange(!checked) }) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange,
        )
    }
}

@Composable
private fun newPlaylistRow(onClick: () -> Unit) {
    // Same row shape as the checkbox rows; the + icon sits in the same
    // 48dp slot a checkbox occupies, so heights line up.
    playlistRow(stringResource(R.string.library_new_playlist_title), onClick = onClick) {
        Box(
            modifier = Modifier.size(48.dp),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = stringResource(R.string.library_new_playlist_cd),
                modifier = Modifier.size(24.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun playlistRow(
    label: String,
    onClick: () -> Unit,
    trailing: @Composable () -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(vertical = Tokens.SpaceXxs)
                .clip(RoundedCornerShape(BluejayTokens().radius.md))
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier =
                Modifier
                    .weight(1f)
                    .padding(start = 12.dp, end = 4.dp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        trailing()
    }
}

// Public: PlaylistOptionsSheet and the companion (second screen) activity
// reuse the same tile.
data class OptionTile(
    val label: String,
    val icon: ImageVector,
    val selected: Boolean = false,
    val onClick: () -> Unit,
    val tone: TileTone = TileTone.Default,
    /** Determinate progress 0..1; null = no bar (or indeterminate). */
    val progress: Float? = null,
    /** Show an indeterminate bar (e.g. "Starting..."). */
    val indeterminate: Boolean = false,
    /** Dimmed, clicks ignored. */
    val disabled: Boolean = false,
    /** Optional long-press action (e.g. pick a download quality). */
    val onLongClick: (() -> Unit)? = null,
)

/**
 * Semantic emphasis for a tile. Danger maps to the M3 error* roles,
 * highlight to primaryContainer, warning to [LocalSemanticColors]
 * (the only semantic role M3 does not provide).
 */
enum class TileTone {
    Default,
    Highlight,
    Warning,
    Danger,
}

/** Cross-fade for tile state colors (M3's own color-change duration). */
private val tileColorSpec = tween<Color>(200, easing = FastOutSlowInEasing)

/**
 * The REAL rendered height of one labelSmall line, measured with the same
 * text pipeline the tile labels use. Don't assume the style's lineHeight
 * applies — the label renders at its natural font height, and a slot sized
 * from the style's lineHeight made the download group ~3dp taller than the
 * tiles beside it.
 */
@Composable
fun rememberOptionLabelLineHeight(): Dp {
    val textMeasurer = rememberTextMeasurer()
    val style = MaterialTheme.typography.labelSmall
    val linePx =
        remember(textMeasurer, style) {
            textMeasurer
                .measure(text = AnnotatedString("Ag"), style = style, maxLines = 1)
                .size
                .height
        }
    return with(LocalDensity.current) { linePx.toDp() }
}

/**
 * Height of one option tile's content stack (inner padding + icon + spacer +
 * one labelSmall line + inner padding) — the download group pins itself to
 * this so its M3 Button measures exactly as tall as the tiles beside it.
 */
@Composable
fun optionTileStackHeight(): Dp =
    Tokens.SpaceMd + Tokens.IconMd + Tokens.SpaceSm + rememberOptionLabelLineHeight() + Tokens.SpaceMd

/**
 * Registers the leading download action in the download group. A plain
 * [Button] (it's an action, not a state) with [ButtonGroupScope.weight] 1f:
 * it takes all the horizontal space left after the unweighted chevron
 * toggle is measured, so the two segments are deliberately unequal while
 * the group still spans its slot. The content stacks icon over a label —
 * or a progress bar, they share one fixed-height slot — with the sheet's
 * own tile spacing, so the segment reads as one of the grid and keeps its
 * height across states.
 *
 * Non-composable on purpose: the ButtonGroup scope itself is not a
 * composable context, only the item's content lambda is.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RowScope.downloadLeadingItem(
    icon: ImageVector,
    label: String?,
    progress: Float?,
    indeterminate: Boolean,
    containerColor: Color,
    contentColor: Color,
    shapes: GroupCornerShapes,
    interactionSource: MutableInteractionSource,
    onClick: () -> Unit,
) {
    val showBar = progress != null || indeterminate
    // The label/progress slot must track the typography, not a fixed dp: the
    // grid tiles (OptionTileView) size their label intrinsically from
    // labelSmall (16sp lineHeight), so at system font scales ≠ 1.0 a 16dp
    // slot makes this segment measure a couple dp taller than the tiles in
    // the same row. Converting the lineHeight to dp keeps the two stacks
    // identical at every scale.
    val labelSlotHeight = rememberOptionLabelLineHeight()
    // Same expressive press-scale as the grid tiles (OptionTileView).
    val pressed by interactionSource.collectIsPressedAsState()
    val pressScale by
        animateFloatAsState(
            targetValue = if (pressed) 1.04f else 1f,
            animationSpec = spatialSpec<Float>(),
            label = "download-press-scale",
        )
    Button(
        onClick = onClick,
                shapes = ButtonShapes(shapes.shape, shapes.pressedShape),
                modifier =
                    Modifier
                        .fillMaxHeight()
                        .weight(1f)
                        .scale(pressScale),
                // Same vertical padding as the sheet's tiles (their inner
                // SpaceMd), so the segment's natural height equals a tile's.
                contentPadding = PaddingValues(all = Tokens.SpaceMd),
                colors =
                    ButtonDefaults.buttonColors(
                        containerColor = containerColor,
                        contentColor = contentColor,
                    ),
                interactionSource = interactionSource,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        modifier = Modifier.size(Tokens.IconMd),
                    )
                    Spacer(modifier = Modifier.height(Tokens.SpaceSm))
                    // Label and progress bar cross-fade inside one slot the
                    // height of a labelSmall line: swapping them changes
                    // nothing about the segment's height.
                    Box(
                        modifier = Modifier.fillMaxWidth().height(labelSlotHeight),
                        contentAlignment = Alignment.Center,
                    ) {
                        // Fully qualified: inside the Column the scope-bound
                        // AnimatedVisibility overloads would win resolution.
                        androidx.compose.animation.AnimatedVisibility(visible = showBar) {
                            if (progress != null) {
                                LinearProgressIndicator(
                                    progress = { progress.coerceIn(0f, 1f) },
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            } else {
                                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                            }
                        }
                        androidx.compose.animation.AnimatedVisibility(visible = !showBar) {
                            Text(
                                text = label.orEmpty(),
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            }
}

/**
 * Registers the trailing icon-only quality toggle in the download group.
 * Unweighted: it shrinks to its content, so the group stays unequal. Its
 * [width] is animated by the caller (to 0 while a download is active, so
 * the progress bar owns the whole segment); [clip]ping to the largest
 * (checked) shape keeps the icon inside while the segment collapses. The
 * toggle anchors an expressive [DropdownMenuPopup] (a sub-window, so it is
 * allowed even from the companion's [android.app.Presentation] context, where
 * a [Dialog] would crash with a window-type mismatch).
 * Non-composable on purpose, see [downloadLeadingItem].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RowScope.downloadQualityItem(
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    enabled: Boolean,
    width: Dp,
    selectedQuality: DownloadQuality?,
    onQualitySelected: (DownloadQuality) -> Unit,
    shapes: GroupCornerShapes,
    interactionSource: MutableInteractionSource,
) {
    SplitArrowToggle(
        expanded = expanded,
        onExpandedChange = onExpandedChange,
        width = width,
        enabled = enabled,
        shapes = shapes,
        contentDescription = stringResource(R.string.video_download_quality_cd),
        interactionSource = interactionSource,
    ) {
        DropdownMenuGroup(shapes = MenuDefaults.groupShape(0, 1)) {
            MenuDefaults.DropdownMenuGroupLabel { Text(stringResource(R.string.video_download_quality)) }
            val count = DownloadQuality.Options.size
            DownloadQuality.Options.forEachIndexed { index, quality ->
                CheckableDropdownMenuItem(
                    checked = quality == selectedQuality,
                    onCheckedChange = {
                        onQualitySelected(quality)
                        onExpandedChange(false)
                    },
                    text = { Text(quality.label) },
                    shapes = MenuDefaults.itemShape(index, count),
                    checkedLeadingIcon = {
                        Icon(Icons.Filled.Check, contentDescription = null)
                    },
                )
            }
        }
    }
}

/**
 * Download control for the options sheets. One plain Row (see HideTileGroup): a
 * ButtonGroup would measure the fixed-width chevron at 0 in material3 beta02.
 * every state — the grid-tile corner recipe, the tiles' colors, and the
 * expressive width animation — with deliberately unequal segments: the
 * leading action takes the remaining width, the trailing icon-only quality
 * toggle shrinks to its content. While a download is active the chevron
 * animates away (width → 0, faded) and the leading segment shows the
 * progress bar in place of its label; when done it becomes the delete
 * action. Because the segment keeps the tile's content stack (and thus
 * height) in every state, switching states never jumps the layout.
 *
 * [onDownload] is state-aware (the host switches on the current state),
 * so it doubles as cancel (while downloading) and delete (when done).
 */
@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun DownloadSection(
    state: DownloadButtonState,
    onDownload: () -> Unit,
    onDownloadWithQuality: ((DownloadQuality) -> Unit)?,
    modifier: Modifier = Modifier,
) {
    var showQualityMenu by remember { mutableStateOf(false) }
    var selectedQuality by remember { mutableStateOf<DownloadQuality?>(null) }
    val downloadSource = remember { MutableInteractionSource() }
    val qualitySource = remember { MutableInteractionSource() }
    val radius = BluejayTokens().radius
    val scheme = MaterialTheme.colorScheme
    val semantic = LocalSemanticColors.current
    val showQuality = onDownloadWithQuality != null && state is DownloadButtonState.Idle
    // The chevron's fixed width when visible: its icon plus the item's
    // horizontal content padding, both tokens.
    val chevronWidth by
        animateDpAsState(
            targetValue = if (showQuality) Tokens.IconMd + Tokens.SpaceMd * 2 else 0.dp,
            animationSpec = tween(300, easing = FastOutSlowInEasing),
            label = "download-chevron-width",
        )
    // The tiles' default color at rest, the tiles' state tones otherwise.
    val container by
        animateColorAsState(
            targetValue =
                when (state) {
                    is DownloadButtonState.Downloaded -> scheme.errorContainer
                    is DownloadButtonState.Downloading -> semantic.warning
                    is DownloadButtonState.Starting -> scheme.primaryContainer
                    is DownloadButtonState.Idle -> scheme.surfaceContainer
                },
            animationSpec = tileColorSpec,
            label = "download-container",
        )
    val content by
        animateColorAsState(
            targetValue =
                when (state) {
                    is DownloadButtonState.Downloaded -> scheme.onErrorContainer
                    is DownloadButtonState.Downloading -> semantic.onWarning
                    is DownloadButtonState.Starting -> scheme.onPrimaryContainer
                    is DownloadButtonState.Idle -> scheme.onSurfaceVariant
                },
            animationSpec = tileColorSpec,
            label = "download-content",
        )
    // Plain Row: the caller pins the height (optionTileStackHeight), and
    // IntrinsicSize.Max here would size the Row by the Button's max
    // intrinsic — a few dp over its content (see the download group).
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(Tokens.SpaceXs),
    ) {
        downloadLeadingItem(
            icon =
                when (state) {
                    is DownloadButtonState.Downloaded -> Icons.Filled.Delete
                    // A running download offers itself as the cancel action.
                    is DownloadButtonState.Starting, is DownloadButtonState.Downloading ->
                        Icons.Filled.Stop
                    is DownloadButtonState.Idle -> Download
                },
            label =
                when (state) {
                    is DownloadButtonState.Idle -> stringResource(R.string.video_download)
                    is DownloadButtonState.Downloaded -> stringResource(R.string.video_delete_download)
                    else -> null
                },
            progress = (state as? DownloadButtonState.Downloading)?.progress,
            indeterminate = state is DownloadButtonState.Starting,
            containerColor = container,
            contentColor = content,
            shapes = tileFlowGroupShapes(GroupPosition.First, radius),
            interactionSource = downloadSource,
            onClick = onDownload,
        )
        if (onDownloadWithQuality != null) {
            downloadQualityItem(
                expanded = showQualityMenu,
                onExpandedChange = { showQualityMenu = it },
                enabled = showQuality,
                width = chevronWidth,
                selectedQuality = selectedQuality,
                onQualitySelected = { quality ->
                    selectedQuality = quality
                    onDownloadWithQuality?.invoke(quality)
                },
                shapes = tileFlowGroupShapes(GroupPosition.Last, radius),
                interactionSource = qualitySource,
            )
        }
    }
}

