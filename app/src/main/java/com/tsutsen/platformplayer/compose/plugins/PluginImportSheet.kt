package com.tsutsen.platformplayer.compose.plugins

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.tsutsen.platformplayer.UIDialogs
import com.tsutsen.platformplayer.api.media.models.channels.IPlatformChannel
import com.tsutsen.platformplayer.api.media.models.playlists.IPlatformPlaylistDetails
import com.tsutsen.platformplayer.api.media.models.video.SerializedPlatformVideo
import com.tsutsen.platformplayer.api.media.platforms.js.SourcePluginConfig
import com.tsutsen.platformplayer.core.designsystem.component.InlineLoadingIndicator
import com.tsutsen.platformplayer.core.designsystem.theme.BluejayTokens
import com.tsutsen.platformplayer.core.designsystem.theme.Tokens
import com.tsutsen.platformplayer.core.model.VideoCard
import com.tsutsen.platformplayer.di.LibraryRepositoryEntryPoint
import com.tsutsen.platformplayer.logging.Logger
import com.tsutsen.platformplayer.states.StatePlatform
import com.tsutsen.platformplayer.states.StatePlaylists
import com.tsutsen.platformplayer.states.StateSubscriptions
import com.tsutsen.platformplayer.states.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val TAG = "PluginImportSheet"

// Slow the one-by-one import resolution down (same rule as the legacy app) so
// large channel lists don't trip the platform's rate limit.
private const val IMPORT_SLOWDOWN_INDEX = 100
private const val IMPORT_SLOWDOWN_EVERY = 10
private const val IMPORT_SLOWDOWN_DELAY_MS = 1000L

// Import item — a raw URL resolved into real details (name, thumbnail, and for
// playlists the video count) one at a time while the import sheet loads.
sealed class ImportItem {
    abstract val url: String
    abstract val name: String
    abstract val thumbnail: String?
}

data class ImportChannel(
    override val url: String,
    override val name: String,
    override val thumbnail: String?,
    val channel: IPlatformChannel,
) : ImportItem()

data class ImportPlaylist(
    override val url: String,
    override val name: String,
    override val thumbnail: String?,
    val videoCount: Int,
    val details: IPlatformPlaylistDetails,
) : ImportItem()

/**
 * The subscription/playlist picker used by the plugin detail page and the
 * first-setup auth step. It owns its loading, selection and write-back so the
 * caller only decides when to show it and with which source.
 *
 * [importType] is "subscriptions" or "playlists".
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PluginImportSheet(
    config: SourcePluginConfig,
    importType: String,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val libraryRepository =
        remember(context) {
            dagger.hilt.EntryPoints.get(
                context.applicationContext,
                LibraryRepositoryEntryPoint::class.java,
            ).libraryRepository()
        }

    var importTotal by remember { mutableIntStateOf(-1) }
    var importItems by remember { mutableStateOf<List<ImportItem>>(emptyList()) }
    var importSelected by remember { mutableStateOf<Set<String>>(emptySet()) }
    var importResolving by remember { mutableStateOf(true) }
    var importError by remember { mutableStateOf<String?>(null) }
    var isImporting by remember { mutableStateOf(false) }
    var importedCount by remember { mutableIntStateOf(0) }

    LaunchedEffect(config.id, importType) {
        importResolving = true
        importError = null
        try {
            val client = StatePlatform.instance.getClient(config.id)
            val urls =
                withContext(Dispatchers.IO) {
                    when (importType) {
                        "subscriptions" -> {
                            client
                                .getUserSubscriptions()
                                .distinct()
                                .filter { !StateSubscriptions.instance.isSubscribed(it) }
                                .toList()
                        }

                        else -> {
                            client.getUserPlaylists().distinct().toList()
                        }
                    }
                }
            importTotal = urls.size
            urls.forEachIndexed { index, url ->
                try {
                    val item =
                        withContext(Dispatchers.IO) {
                            when (importType) {
                                "subscriptions" -> {
                                    val channel =
                                        StatePlatform.instance.getChannelLive(url, false)
                                    ImportChannel(
                                        url,
                                        channel.name,
                                        channel.thumbnail,
                                        channel,
                                    )
                                }

                                else -> {
                                    val playlist =
                                        StatePlatform.instance.getPlaylist(url)
                                    ImportPlaylist(
                                        url,
                                        playlist.name,
                                        playlist.thumbnail,
                                        playlist.videoCount,
                                        playlist,
                                    )
                                }
                            }
                        }
                    importItems = importItems + item
                } catch (e: Exception) {
                    Logger.w(TAG, "Failed to resolve $url", e)
                }
                if (
                    index >= IMPORT_SLOWDOWN_INDEX &&
                    index % IMPORT_SLOWDOWN_EVERY == 0
                ) {
                    delay(IMPORT_SLOWDOWN_DELAY_MS)
                }
            }
        } catch (e: Exception) {
            Logger.e(TAG, "Failed to load import list", e)
            importError = e.message ?: "Failed to load"
            importTotal = 0
        }
        importResolving = false
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(bottom = 16.dp),
        ) {
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Tokens.SpaceLg, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text =
                        if (importTotal == -1) {
                            "Loading…"
                        } else {
                            "${importItems.size}/$importTotal"
                        },
                    style = MaterialTheme.typography.titleMedium,
                )
                if (importResolving) {
                    Spacer(Modifier.width(12.dp))
                    InlineLoadingIndicator(size = 16.dp)
                }
                Spacer(Modifier.weight(1f))
                val allSelected =
                    importItems.isNotEmpty() &&
                        importSelected.size == importItems.size
                TextButton(
                    onClick = {
                        importSelected =
                            if (allSelected) {
                                emptySet()
                            } else {
                                importItems.map { it.url }.toSet()
                            }
                    },
                ) {
                    Text(if (allSelected) "Deselect all" else "Select all")
                }
            }

            importError?.let { error ->
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(horizontal = Tokens.SpaceLg),
                )
            }

            if (importTotal == 0 && importError == null) {
                Text(
                    text =
                        if (importType == "subscriptions") {
                            "You're already subscribed to all of the plugin's channels"
                        } else {
                            "No playlists found"
                        },
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(horizontal = Tokens.SpaceLg),
                )
            }

            LazyColumn(modifier = Modifier.weight(1f)) {
                items(importItems, key = { it.url }) { item ->
                    val checked = item.url in importSelected
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                // The whole row toggles selection; the checkbox
                                // is just its indicator.
                                .clickable {
                                    importSelected =
                                        if (checked) {
                                            importSelected - item.url
                                        } else {
                                            importSelected + item.url
                                        }
                                }
                                .padding(
                                    horizontal = Tokens.SpaceLg,
                                    vertical = 4.dp,
                                ),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(
                            checked = checked,
                            onCheckedChange = null,
                        )
                        if (item.thumbnail != null) {
                            AsyncImage(
                                model = item.thumbnail,
                                contentDescription = null,
                                modifier =
                                    Modifier
                                        .size(Tokens.AvatarMd)
                                        .padding(start = Tokens.SpaceSm)
                                        .clip(RoundedCornerShape(BluejayTokens().radius.sm)),
                                contentScale = ContentScale.Crop,
                            )
                        }
                        Column(
                            modifier =
                                Modifier
                                    .weight(1f)
                                    .padding(start = 8.dp),
                        ) {
                            Text(
                                text = item.name,
                                style = MaterialTheme.typography.bodyLarge,
                            )
                            if (item is ImportPlaylist) {
                                Text(
                                    text =
                                        "${item.videoCount} ${
                                            if (item.videoCount == 1) {
                                                "video"
                                            } else {
                                                "videos"
                                            }
                                        }",
                                    style = MaterialTheme.typography.bodySmall,
                                    color =
                                        MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(start = Tokens.SpaceLg, end = Tokens.SpaceLg, top = 8.dp),
            ) {
                Spacer(Modifier.weight(1f))
                TextButton(onClick = onDismiss) {
                    Text("Cancel")
                }
                Button(
                    onClick = {
                        isImporting = true
                        importedCount = 0
                        val toImport =
                            importItems.filter { it.url in importSelected }
                        coroutineScope.launch {
                            var success = 0
                            withContext(Dispatchers.IO) {
                                for (item in toImport) {
                                    try {
                                        when (item) {
                                            is ImportChannel -> {
                                                StateSubscriptions.instance.addSubscription(
                                                    item.channel,
                                                )
                                            }

                                            is ImportPlaylist -> {
                                                val playlist = item.details.toPlaylist()
                                                // The Library screen reads Room,
                                                // not the legacy StatePlaylists
                                                // store. Import there first so
                                                // the playlists actually appear.
                                                libraryRepository.importPlaylist(
                                                    name = playlist.name,
                                                    videos = playlist.videos.map { it.toVideoCard() },
                                                    thumbnailUrl = item.thumbnail,
                                                )
                                                // Keep the legacy store in sync for
                                                // downloads/queue consumers.
                                                runCatching {
                                                    StatePlaylists.instance.createOrUpdatePlaylist(
                                                        playlist,
                                                        true,
                                                    )
                                                }.onFailure {
                                                    Logger.w(TAG, "Legacy playlist mirror failed", it)
                                                }
                                            }
                                        }
                                        success++
                                    } catch (e: Exception) {
                                        Logger.e(
                                            TAG,
                                            "Failed to import ${item.url}",
                                            e,
                                        )
                                    }
                                    importedCount = success
                                }
                            }
                            isImporting = false
                            onDismiss()
                            val noun =
                                if (importType == "playlists") {
                                    "playlist"
                                } else {
                                    "subscription"
                                }
                            UIDialogs.toast(
                                context,
                                "Imported $success $noun${
                                    if (success == 1) "" else "s"
                                }",
                            )
                        }
                    },
                    enabled = importSelected.isNotEmpty() && !isImporting,
                ) {
                    Text(
                        if (isImporting) {
                            "Importing $importedCount/${importSelected.size}…"
                        } else {
                            "Import (${importSelected.size})"
                        },
                    )
                }
            }
        }
    }
}

/** Engine playlist video → the library's card/row shape. */
private fun SerializedPlatformVideo.toVideoCard(): VideoCard =
    VideoCard(
        id = url,
        title = name,
        thumbnailUrl = thumbnails.getHQThumbnail() ?: thumbnails.getLQThumbnail(),
        author = author.name,
        authorUrl = author.url,
        authorThumbnailUrl = author.thumbnail,
        durationMs = duration.takeIf { it > 0 }?.times(1000),
        viewCount = viewCount.takeIf { it > 0 },
        publishedAt = datetime?.toInstant()?.toEpochMilli(),
        url = url,
        isLive = isLive,
        isClip = url.contains("/clip/"),
        sourceId = id.pluginId,
    )
