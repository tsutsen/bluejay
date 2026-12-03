package com.tsutsen.platformplayer.gettingstarted

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material.icons.filled.RssFeed
import androidx.compose.material.icons.filled.Subscriptions
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.outlined.StayCurrentPortrait
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.tsutsen.platformplayer.api.media.IPlatformClient
import com.tsutsen.platformplayer.api.media.platforms.js.JSClient
import com.tsutsen.platformplayer.api.media.platforms.js.SourcePluginConfig
import com.tsutsen.platformplayer.auth.LoginScreen
import com.tsutsen.platformplayer.compose.plugins.PluginDetailScene
import com.tsutsen.platformplayer.core.data.repository.SettingsRepository
import com.tsutsen.platformplayer.core.datastore.model.AppPreferences
import com.tsutsen.platformplayer.core.datastore.model.ControllerBinding
import com.tsutsen.platformplayer.core.datastore.model.ControllerPreferences
import com.tsutsen.platformplayer.core.designsystem.component.GroupPosition
import com.tsutsen.platformplayer.core.designsystem.component.groupShape
import com.tsutsen.platformplayer.core.designsystem.icon.DualScreen
import com.tsutsen.platformplayer.core.designsystem.theme.BluejayTokens
import com.tsutsen.platformplayer.core.designsystem.theme.Tokens
import com.tsutsen.platformplayer.core.model.PlayerControllerActions
import com.tsutsen.platformplayer.feature.settings.impl.ChoiceDialog
import com.tsutsen.platformplayer.feature.settings.impl.ControllerBindingPopup
import com.tsutsen.platformplayer.feature.settings.impl.SpawnProbabilityCard
import com.tsutsen.platformplayer.states.EnabledClientResolver
import com.tsutsen.platformplayer.states.StateApp
import com.tsutsen.platformplayer.states.*
import com.tsutsen.platformplayer.states.StatePlatform
import com.tsutsen.platformplayer.states.StatePlugins
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * First-launch getting-started flow: welcome → sources → log in →
 * recommendations → dual screen → controller → done. Mounted full-screen by
 * the app shell while [AppPreferences.gettingStartedCompleted] is false;
 * finishing or skipping persists the flag, so the tour shows only once.
 *
 * Every choice persists live (except the source selection, which applies on
 * "Next" because enabling clients initialises their engines). Tapping a
 * source card opens that plugin's settings (the same detail scene the
 * plugin browser uses) without leaving the flow.
 */
@Composable
fun GettingStartedFlow(
    preferences: AppPreferences,
    settingsRepository: SettingsRepository,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var step by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    // Step 1 — sources. The enabled set is filled in once the plugins have
    // loaded: it is derived from the loaded client list, so reading it
    // earlier would just give an empty set.
    var sources by remember { mutableStateOf(emptyList<IPlatformClient>()) }
    var checkedSources by remember { mutableStateOf<Set<String>>(emptySet()) }
    var selectedSourceUrl by remember { mutableStateOf<String?>(null) }
    // A source's Login button hands its config over: the login screen is
    // hosted inside the overlay, because navigating the main graph (as the
    // plugin browser does) would land on the hidden screen underneath.
    var loginConfig by remember { mutableStateOf<SourcePluginConfig?>(null) }
    // Bumped after login/logout so the auth step re-reads plugin auth state.
    var authVersion by remember { mutableIntStateOf(0) }
    var authEnabled by remember { mutableStateOf(false) }
    // Import requested from the auth step: open the plugin's hosted detail
    // scene with its subscription/playlist import sheet already open.
    var importSourceUrl by remember { mutableStateOf<String?>(null) }
    var importType by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(step) {
        if (step == 1 && sources.isEmpty()) {
            // Built-in plugins load shortly after start; poll briefly.
            var waited = 0
            while (sources.isEmpty() && waited < 40) {
                sources = StatePlatform.instance.getAvailableClients()
                if (sources.isEmpty()) {
                    delay(500)
                    waited++
                }
            }
            // Now that the plugins are loaded, fetch the currently enabled
            // ones and check them.
            checkedSources = EnabledClientResolver.enabledClientIdSet()
        }
    }

    // Every available client, sorted by name like the plugin browser.
    val availableSources =
        remember(sources) { sources.sortedBy { it.name.lowercase() } }

    // Step 4 — dual screen
    var dualScreen by remember { mutableStateOf(preferences.dualScreen) }
    var dualPages by remember { mutableStateOf(preferences.dualScreenPages.toSet()) }

    // Step 5 — controller
    var controllerEnabled by remember { mutableStateOf(preferences.controller.enabled) }
    var mappings by remember { mutableStateOf(preferences.controller.mappings.toMap()) }
    var bindingAction by remember { mutableStateOf<PlayerControllerActions.Action?>(null) }

    // Step 3 — recommendations (persisted live).
    var homebrew by remember { mutableStateOf(preferences.homebrewRecommendations) }
    var sourcePicks by remember { mutableStateOf(preferences.sourceYoutubeFeed) }
    var sourceSubscriptions by remember { mutableStateOf(preferences.sourceSubscriptions) }
    var sourceTopCreators by remember { mutableStateOf(preferences.sourceTopCreators) }
    var probCut1 by remember { mutableIntStateOf(preferences.probCut1) }
    var probCut2 by remember { mutableIntStateOf(preferences.probCut2) }
    var recency by remember { mutableStateOf(preferences.recency) }

    // Expressive step transition: fade + slide on each step change.
    val entrance = remember { Animatable(0f) }
    LaunchedEffect(step) {
        entrance.snapTo(0f)
        entrance.animateTo(1f, tween(durationMillis = 320, easing = FastOutSlowInEasing))
    }

    Box(
        modifier =
            modifier
                .fillMaxSize()
                .systemBarsPadding()
                .background(MaterialTheme.colorScheme.background),
    ) {
        // System back from a hosted screen (plugin detail, login) returns
        // to the flow instead of finishing the activity.
        BackHandler(enabled = selectedSourceUrl != null || loginConfig != null) {
            if (loginConfig != null) {
                loginConfig = null
            } else {
                selectedSourceUrl = null
                importSourceUrl = null
                importType = null
                checkedSources = EnabledClientResolver.enabledClientIdSet()
            }
        }
        // Step content: centered in a box (so it scrolls instead of
        // clipping when a step is longer than the viewport).
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(
                        start = Tokens.SpaceXl,
                        end = Tokens.SpaceXl,
                        // Clear the progress dots up top and leave room
                        // above the headline on every step.
                        top = Tokens.SpaceXl * 2,
                        // Keep content clear of the bottom dock.
                        bottom = Tokens.SpaceXl * 3 + Tokens.SpaceMd,
                    ),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .graphicsLayer {
                            alpha = entrance.value
                            translationY = (1f - entrance.value) * 24f
                        },
            ) {
            key(step) {
                when (step) {
                    0 -> WelcomeStep()
                    1 -> SourcesStep(
                            sources = availableSources,
                            checked = checkedSources,
                            onToggle = { id ->
                                checkedSources =
                                    if (id in checkedSources) checkedSources - id
                                    else checkedSources + id
                            },
                            onOpenSettings = { url ->
                                selectedSourceUrl = url
                                importSourceUrl = null
                                importType = null
                            },
                        )
                    2 -> AuthStep(
                            sources =
                                availableSources
                                    .filter { it.id in checkedSources }
                                    .filterIsInstance<JSClient>()
                                    .map { it.config },
                            enabled = authEnabled,
                            authVersion = authVersion,
                            onEnabledChange = { authEnabled = it },
                            onLogin = { cfg -> loginConfig = cfg },
                            onLogout = { cfg ->
                                scope.launch {
                                    StatePlugins.instance.setPluginAuth(cfg.id, null)
                                    authVersion++
                                    withContext(Dispatchers.IO) {
                                        StatePlatform.instance.reloadClient(context, cfg.id)
                                    }
                                }
                            },
                            onImport = { cfg, type ->
                                val url = cfg.sourceUrl ?: return@AuthStep
                                importSourceUrl = url
                                importType = type
                                selectedSourceUrl = url
                            },
                        )
                    3 -> RecommendationsStep(
                            enabled = homebrew,
                            onEnabledChange = {
                                homebrew = it
                                scope.launch { settingsRepository.setHomebrewRecommendations(it) }
                            },
                            sourcePicks = sourcePicks,
                            onSourcePicksChange = {
                                sourcePicks = it
                                scope.launch { settingsRepository.setSourceYoutubeFeed(it) }
                            },
                            sourceSubscriptions = sourceSubscriptions,
                            onSourceSubscriptionsChange = {
                                sourceSubscriptions = it
                                scope.launch { settingsRepository.setSourceSubscriptions(it) }
                            },
                            sourceTopCreators = sourceTopCreators,
                            onSourceTopCreatorsChange = {
                                sourceTopCreators = it
                                scope.launch { settingsRepository.setSourceTopCreators(it) }
                            },
                            cut1 = probCut1,
                            cut2 = probCut2,
                            onCutsChange = { a, b ->
                                probCut1 = a
                                probCut2 = b
                                scope.launch { settingsRepository.setProbCuts(a, b) }
                            },
                            recency = recency,
                            onRecencyChange = {
                                recency = it
                                scope.launch { settingsRepository.setRecency(it) }
                            },
                        )
                    4 -> DualScreenStep(
                            enabled = dualScreen,
                            pages = dualPages,
                            onEnabledChange = { enabled ->
                                dualScreen = enabled
                                scope.launch { settingsRepository.updateGeneral("dualScreen", enabled) }
                            },
                            onPagesChange = { pages ->
                                dualPages = pages
                                scope.launch { settingsRepository.updateDualScreenPages(pages.toList()) }
                            },
                        )
                    5 -> ControllerStep(
                            enabled = controllerEnabled,
                            mappings = mappings,
                            onEnabledChange = { enabled ->
                                controllerEnabled = enabled
                                scope.launch {
                                    settingsRepository.updateControllerSettings(
                                        ControllerPreferences(
                                            enabled = enabled,
                                            mappings = mappings,
                                            seekBackSeconds = preferences.controller.seekBackSeconds,
                                            seekForwardSeconds = preferences.controller.seekForwardSeconds,
                                        )
                                    )
                                }
                            },
                            onRemap = { action -> bindingAction = action },
                        )
                    6 -> DoneStep()
                    }
                }
            }
        }

        // Bottom dock: back / next (or skip / first setup / done) on every step.
        FlowDock(
            modifier = Modifier.align(Alignment.BottomCenter),
            back =
                when (step) {
                    0 -> Pair("Skip setup", onFinished)
                    6 -> null
                    else -> Pair("Back", { step-- })
                },
            primary =
                when (step) {
                    0 -> Pair("First setup", { step = 1 })
                    6 -> Pair("Done", onFinished)
                    else ->
                        Pair("Next", {
                            scope.launch {
                                if (step == 1) {
                                    StatePlatform.instance.selectClients(*(checkedSources.toTypedArray()))
                                }
                                step++
                            }
                        })
                },
        )

        // Progress dots (steps 1..6)
        if (step in 1..6) {
            Row(
                modifier =
                    Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = Tokens.SpaceLg),
                horizontalArrangement = Arrangement.spacedBy(Tokens.SpaceXs),
            ) {
                repeat(6) { i ->
                    Dot(active = i < step || step == 6)
                }
            }
        }

        // The hosted screens live inside the padded root box, so they keep
        // the same system-bar clearance as the steps themselves.

        // A source card's tap: the plugin's settings, hosted in the overlay so
        // the flow stays alive underneath (same scene the plugin browser uses).
    selectedSourceUrl?.let { url ->
        Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            PluginDetailScene(
                configUrl = url,
                installedPlugins = sources.filterIsInstance<JSClient>().map { it.config },
                initialImportType = if (url == importSourceUrl) importType else null,
                onBack = {
                    selectedSourceUrl = null
                    importSourceUrl = null
                    importType = null
                    // The detail scene can toggle the plugin's enable state —
                    // resync the flow's selection so "Next" doesn't clobber it.
                    checkedSources = EnabledClientResolver.enabledClientIdSet()
                },
                onLogin = { cfg -> loginConfig = cfg },
            )
        }
    }

    // Login hosted in the overlay (see loginConfig). On success the auth is
    // applied the same way the plugin detail scene does it on the main
    // screen, and both hosted screens close back to the sources step.
    loginConfig?.let { cfg ->
        Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            LoginScreen(
                config = cfg,
                onLogin = { auth ->
                    if (auth != null) {
                        StatePlugins.instance.setPluginAuth(cfg.id, auth)
                        // Logging in implies the source is wanted: enable it.
                        if (!EnabledClientResolver.isClientEnabled(cfg.id)) {
                            StateApp.instance.scope.launch(Dispatchers.IO) {
                                StatePlatform.instance.enableClient(listOf(cfg.id))
                            }
                        }
                        StateApp.instance.scope.launch(Dispatchers.IO) {
                            StatePlatform.instance.reloadClient(StateApp.instance.context, cfg.id)
                        }
                    }
                    checkedSources = EnabledClientResolver.enabledClientIdSet()
                    authVersion++
                    loginConfig = null
                    selectedSourceUrl = null
                    importSourceUrl = null
                    importType = null
                },
                onBack = { loginConfig = null },
            )
        }
    }

    // Controller key capture (reuses the Settings capture popup)
    bindingAction?.let { action ->
        ControllerBindingPopup(
            action = action,
            onBound = { keyCode, deviceName ->
                val newMappings =
                    mappings + (action.id to ControllerBinding(keyCode = keyCode, deviceName = deviceName))
                mappings = newMappings
                scope.launch {
                    settingsRepository.updateControllerSettings(
                        ControllerPreferences(
                            enabled = controllerEnabled,
                            mappings = newMappings,
                            seekBackSeconds = preferences.controller.seekBackSeconds,
                            seekForwardSeconds = preferences.controller.seekForwardSeconds,
                        )
                    )
                }
                bindingAction = null
            },
            onClear = {
                val newMappings = mappings - action.id
                mappings = newMappings
                scope.launch {
                    settingsRepository.updateControllerSettings(
                        ControllerPreferences(
                            enabled = controllerEnabled,
                            mappings = newMappings,
                            seekBackSeconds = preferences.controller.seekBackSeconds,
                            seekForwardSeconds = preferences.controller.seekForwardSeconds,
                        )
                    )
                }
                bindingAction = null
            },
            onDismiss = { bindingAction = null },
        )
    }
    }
}

/** Bottom action dock: a surface bar with the secondary action left, primary right. */
@Composable
private fun FlowDock(
    back: Pair<String, () -> Unit>?,
    primary: Pair<String, () -> Unit>,
    modifier: Modifier = Modifier,
) {
    val radius = BluejayTokens().radius.lg
    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .background(
                    MaterialTheme.colorScheme.surfaceContainer,
                    RoundedCornerShape(topStart = radius, topEnd = radius),
                ),
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Tokens.SpaceXl, vertical = Tokens.SpaceMd),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            back?.let {
                TextButton(onClick = it.second) { Text(it.first) }
                Spacer(Modifier.weight(1f))
            }
            Button(onClick = primary.second) {
                Text(primary.first)
            }
        }
    }
}

/** Step header: the step icon alongside the title, not above it. */
@Composable
private fun StepHeader(icon: ImageVector, title: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.weight(1f))
        Icon(
            icon,
            contentDescription = null,
            modifier = Modifier.size(Tokens.IconMd),
            tint = MaterialTheme.colorScheme.primary,
        )
    }
}

@Composable
private fun Dot(active: Boolean, modifier: Modifier = Modifier) {
    Box(
        modifier =
            modifier
                .size(Tokens.SpaceSm)
                .background(
                    shape = RoundedCornerShape(50),
                    color =
                        if (active) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.surfaceVariant,
                ),
    )
}

@Composable
private fun WelcomeStep(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    // The real launcher icon, rendered from the package manager.
    val launcherIcon =
        remember {
            val drawable: android.graphics.drawable.Drawable =
                context.packageManager.getApplicationIcon(context.packageName)
            val sizePx = 96
            val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            drawable.setBounds(0, 0, sizePx, sizePx)
            drawable.draw(canvas)
            bitmap.asImageBitmap()
        }
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Image(
            bitmap = launcherIcon,
            contentDescription = null,
            modifier =
                Modifier
                    .size(Tokens.AvatarXl)
                    .clip(RoundedCornerShape(BluejayTokens().radius.sm)),
        )
        Spacer(Modifier.height(Tokens.SpaceLg))
        Text(
            "Welcome to Bluejay the media app!",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
        )
    }
}

/**
 * Sources as a grid of cards (icon, name, description, enable checkbox).
 * Tapping a card opens that plugin's settings.
 */
@Composable
private fun SourcesStep(
    sources: List<IPlatformClient>,
    checked: Set<String>,
    onToggle: (String) -> Unit,
    onOpenSettings: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        StepHeader(Icons.Default.Extension, "Choose your sources")
        Spacer(Modifier.height(Tokens.SpaceSm))
        Text(
            "Pick the sources you want to watch. You can change this later in Settings.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(Tokens.SpaceLg))
        if (sources.isEmpty()) {
            Text(
                "No sources available yet — you can continue and enable them later.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(Tokens.SpaceMd)) {
                sources.chunked(2).forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(Tokens.SpaceMd),
                    ) {
                        row.forEach { source ->
                            SourceCard(
                                source = source,
                                checked = source.id in checked,
                                onToggle = { onToggle(source.id) },
                                onOpenSettings = {
                                    (source as? JSClient)
                                        ?.config
                                        ?.sourceUrl
                                        ?.let(onOpenSettings)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                            )
                        }
                        if (row.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun SourceCard(
    source: IPlatformClient,
    checked: Boolean,
    onToggle: () -> Unit,
    onOpenSettings: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    // Half-width cards in portrait: the checkbox and chevron get their own
    // bottom row (checkbox left, chevron right) so the title and subtitle
    // keep the full middle width instead of wrapping one letter per line.
    FlowCard(
        icon = Icons.Default.Extension,
        title = source.name,
        subtitle = (source as? JSClient)?.config?.description,
        iconUrl = StatePlugins.instance.getPluginIconUriOrNull(source.id),
        onClick = onOpenSettings,
        modifier = modifier,
        weightMainRow = true,
        bottomRow = {
            Switch(checked = checked, onCheckedChange = { onToggle() })
            Spacer(Modifier.weight(1f))
            // Settings cards' language: the chevron marks a card you can open.
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        },
    )
}

/**
 * The flow's option card: the settings cards' visual language (icon tile,
 * title, subtitle) with a caller-provided trailing control and optional
 * card-level tap.
 */
@Composable
private fun FlowCard(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    iconUrl: String? = null,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    groupPosition: GroupPosition = GroupPosition.Single,
    trailing: (@Composable RowScope.() -> Unit)? = null,
    // Controls that get a row of their own below the icon+text row instead
    // of squeezing the middle column (used by the half-width source cards).
    bottomRow: (@Composable RowScope.() -> Unit)? = null,
    // Extra content below [bottomRow] (full-width rows of actions).
    footer: (@Composable () -> Unit)? = null,
    // Stretch the icon+text row so [bottomRow] sits flush at the card's
    // bottom (only valid when the card is given a bounded height, e.g. the
    // paired half-width source cards in the grid).
    weightMainRow: Boolean = false,
) {
    Card(
        modifier =
            modifier
                .fillMaxWidth()
                .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = groupShape(groupPosition),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(Tokens.SpaceMd),
        ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    // With a bottom row, the main row takes all leftover
                    // height so the bottom row sits flush at the card's
                    // bottom (the grid stretches paired cards equal).
                    .then(
                        if (bottomRow != null && weightMainRow) Modifier.weight(1f)
                        else Modifier
                    ),
            horizontalArrangement = Arrangement.spacedBy(Tokens.SpaceMd),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier =
                    Modifier
                        .size(Tokens.AvatarMd)
                        .background(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(BluejayTokens().radius.sm),
                        ),
                contentAlignment = Alignment.Center,
            ) {
                if (iconUrl != null) {
                    AsyncImage(
                        model = iconUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier =
                            Modifier
                                .fillMaxSize()
                                .clip(MaterialTheme.shapes.small),
                    )
                } else {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(Tokens.IconMd),
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium,
                )
                subtitle?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            trailing?.let { it() }
        }
        bottomRow?.let { row ->
            Spacer(Modifier.height(Tokens.SpaceSm))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                row()
            }
        }
        footer?.let {
            Spacer(Modifier.height(Tokens.SpaceSm))
            it()
        }
        }
    }
}

@Composable
private fun AuthStep(
    sources: List<SourcePluginConfig>,
    enabled: Boolean,
    authVersion: Int,
    onEnabledChange: (Boolean) -> Unit,
    onLogin: (SourcePluginConfig) -> Unit,
    onLogout: (SourcePluginConfig) -> Unit,
    onImport: (SourcePluginConfig, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        StepHeader(Icons.AutoMirrored.Filled.Login, "Log into your sources?")
        Spacer(Modifier.height(Tokens.SpaceSm))
        Text(
            "Logging in lets a source sync your recommendations, subscriptions and playlists.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(Tokens.SpaceMd))
        FlowCard(
            icon = Icons.AutoMirrored.Filled.Login,
            title = "Authentication",
            subtitle = "You can log into your sources to sync recommendations and playlists",
            groupPosition =
                if (enabled) GroupPosition.First else GroupPosition.Single,
            trailing = {
                Switch(checked = enabled, onCheckedChange = onEnabledChange)
            },
        )
        if (enabled) {
            Spacer(Modifier.height(Tokens.SpaceSm))
            if (sources.isEmpty()) {
                Text(
                    "Enable at least one source on the previous page to log into it.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(Tokens.SpaceXs)) {
                    sources.forEachIndexed { index, config ->
                        val auth =
                            remember(config.id, authVersion) {
                                StatePlugins.instance.getPlugin(config.id)?.getAuth()
                            }
                        AuthSourceCard(
                            config = config,
                            auth = auth,
                            onLogin = { onLogin(config) },
                            onLogout = { onLogout(config) },
                            onImport = { type -> onImport(config, type) },
                            groupPosition = GroupPosition.fromIndex(index, sources.size),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AuthSourceCard(
    config: SourcePluginConfig,
    auth: com.tsutsen.platformplayer.api.media.platforms.js.SourceAuth?,
    onLogin: () -> Unit,
    onLogout: () -> Unit,
    onImport: (String) -> Unit,
    groupPosition: GroupPosition,
) {
    val loggedIn = auth != null
    val username = auth?.usernameOrNull()
    FlowCard(
        icon = Icons.Default.Extension,
        iconUrl = StatePlugins.instance.getPluginIconUriOrNull(config.id),
        title = config.name,
        subtitle =
            if (!loggedIn) {
                "Not logged in"
            } else {
                username?.let { "Logged in as $it" } ?: "Logged in"
            },
        groupPosition = groupPosition,
        bottomRow = {
            if (loggedIn) {
                TextButton(onClick = onLogout) {
                    Text(username?.let { "Log out from $it" } ?: "Log out")
                }
                Spacer(Modifier.weight(1f))
            } else {
                Button(onClick = onLogin) { Text("Login") }
                Spacer(Modifier.weight(1f))
            }
        },
        footer =
            if (loggedIn) {
                {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(Tokens.SpaceSm),
                    ) {
                        OutlinedButton(
                            onClick = { onImport("subscriptions") },
                            modifier = Modifier.weight(1f),
                        ) {
                            Text("Load subscriptions", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        OutlinedButton(
                            onClick = { onImport("playlists") },
                            modifier = Modifier.weight(1f),
                        ) {
                            Text("Load playlists", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            } else {
                null
            },
    )
}

@Composable
private fun RecommendationsStep(
    enabled: Boolean,
    onEnabledChange: (Boolean) -> Unit,
    sourcePicks: Boolean,
    onSourcePicksChange: (Boolean) -> Unit,
    sourceSubscriptions: Boolean,
    onSourceSubscriptionsChange: (Boolean) -> Unit,
    sourceTopCreators: Boolean,
    onSourceTopCreatorsChange: (Boolean) -> Unit,
    cut1: Int,
    cut2: Int,
    onCutsChange: (Int, Int) -> Unit,
    recency: String,
    onRecencyChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showRecency by remember { mutableStateOf(false) }
    Column(modifier = modifier.fillMaxWidth()) {
        StepHeader(Icons.Default.RssFeed, "Recommendations")
        Spacer(Modifier.height(Tokens.SpaceSm))
        Text(
            "Build your home feed from the sources you already follow.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(Tokens.SpaceMd))
        FlowCard(
            icon = Icons.Default.RssFeed,
            title = "Homebrew feed",
            subtitle = "Allows customizable recommendations without logging in",
            groupPosition =
                if (enabled) GroupPosition.First else GroupPosition.Single,
            trailing = {
                Switch(checked = enabled, onCheckedChange = onEnabledChange)
            },
        )
        if (enabled) {
            Spacer(Modifier.height(Tokens.SpaceXs))
            Column(verticalArrangement = Arrangement.spacedBy(Tokens.SpaceXs)) {
                FlowCard(
                    icon = Icons.Default.PlayCircle,
                    title = "Source picks",
                    subtitle = "Home feed from your sources",
                    groupPosition = GroupPosition.Middle,
                    trailing = {
                        Switch(checked = sourcePicks, onCheckedChange = onSourcePicksChange)
                    },
                )
                FlowCard(
                    icon = Icons.Default.Subscriptions,
                    title = "Subscriptions",
                    subtitle = "Recent unwatched videos from subscribed channels",
                    groupPosition = GroupPosition.Middle,
                    trailing = {
                        Switch(
                            checked = sourceSubscriptions,
                            onCheckedChange = onSourceSubscriptionsChange,
                        )
                    },
                )
                FlowCard(
                    icon = Icons.Default.Groups,
                    title = "Top creators",
                    subtitle = "Recent unwatched videos from creators you watch most",
                    groupPosition = GroupPosition.Middle,
                    trailing = {
                        Switch(
                            checked = sourceTopCreators,
                            onCheckedChange = onSourceTopCreatorsChange,
                        )
                    },
                )
                SpawnProbabilityCard(
                    enabled = true,
                    cut1 = cut1,
                    cut2 = cut2,
                    sourceYoutubeFeed = sourcePicks,
                    sourceSubscriptions = sourceSubscriptions,
                    sourceTopCreators = sourceTopCreators,
                    onCutsChange = onCutsChange,
                )
                FlowCard(
                    icon = Icons.Default.History,
                    title = "Recency",
                    subtitle = recencyText(recency),
                    groupPosition = GroupPosition.Last,
                    onClick = { showRecency = true },
                    trailing = {
                        Icon(
                            Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    },
                )
            }
            if (showRecency) {
                ChoiceDialog(
                    title = "Recency",
                    options =
                        listOf(
                            "1 week and newer" to "1w",
                            "1 month and newer" to "1m",
                            "3 months and newer" to "3m",
                            "6 months and newer" to "6m",
                            "1 year and newer" to "1y",
                            "3 years and newer" to "3y",
                            "Any time" to "any",
                        ),
                    selected = recency,
                    onSelected = {
                        onRecencyChange(it)
                        showRecency = false
                    },
                    onDismiss = { showRecency = false },
                )
            }
        }
    }
}

private fun recencyText(recency: String): String =
    when (recency) {
        "1w" -> "1 week and newer"
        "1m" -> "1 month and newer"
        "3m" -> "3 months and newer"
        "6m" -> "6 months and newer"
        "1y" -> "1 year and newer"
        "3y" -> "3 years and newer"
        else -> "Any time"
    }

@Composable
private fun DualScreenStep(
    enabled: Boolean,
    pages: Set<String>,
    onEnabledChange: (Boolean) -> Unit,
    onPagesChange: (Set<String>) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        StepHeader(Icons.Outlined.StayCurrentPortrait, "Enable dual screen mode?")
        Spacer(Modifier.height(Tokens.SpaceSm))
        Text(
            "If your device has a second screen, this app can show additional controls and info there!",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(Tokens.SpaceMd))
        FlowCard(
            icon = DualScreen,
            title = "Dual screen",
            subtitle = "Show a second display",
            groupPosition =
                if (enabled) GroupPosition.First else GroupPosition.Single,
            trailing = {
                Switch(checked = enabled, onCheckedChange = onEnabledChange)
            },
        )
        if (enabled) {
            Spacer(Modifier.height(Tokens.SpaceSm))
            Text(
                "Pages to show on the second screen:",
                style = MaterialTheme.typography.titleSmall,
            )
            Spacer(Modifier.height(Tokens.SpaceSm))
            Column(verticalArrangement = Arrangement.spacedBy(Tokens.SpaceXs)) {
                dualPageItems.forEachIndexed { index, page ->
                    FlowCard(
                        icon = page.icon,
                        title = page.title,
                        subtitle = page.description,
                        groupPosition =
                            GroupPosition.fromIndex(index, dualPageItems.size),
                        trailing = {
                            Switch(
                                checked = page.id in pages,
                                onCheckedChange = {
                                    onPagesChange(
                                        if (page.id in pages) pages - page.id else pages + page.id
                                    )
                                },
                            )
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun ControllerStep(
    enabled: Boolean,
    mappings: Map<String, ControllerBinding>,
    onEnabledChange: (Boolean) -> Unit,
    onRemap: (PlayerControllerActions.Action) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        StepHeader(Icons.Outlined.SportsEsports, "Enable controller support?")
        Spacer(Modifier.height(Tokens.SpaceSm))
        Text(
            "Control playback with a gamepad or TV remote.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(Tokens.SpaceMd))
        FlowCard(
            icon = Icons.Outlined.SportsEsports,
            title = "Controller",
            subtitle = "Use a gamepad or TV remote",
            groupPosition =
                if (enabled) GroupPosition.First else GroupPosition.Single,
            trailing = {
                Switch(checked = enabled, onCheckedChange = onEnabledChange)
            },
        )
        if (enabled) {
            Spacer(Modifier.height(Tokens.SpaceSm))
            Text(
                "Default key mappings:",
                style = MaterialTheme.typography.titleSmall,
            )
            Spacer(Modifier.height(Tokens.SpaceSm))
            Column(verticalArrangement = Arrangement.spacedBy(Tokens.SpaceXs)) {
                PlayerControllerActions.ALL.forEachIndexed { index, action ->
                    val bound = mappings[action.id]
                    val keyLabel =
                        PlayerControllerActions.labelFor(bound?.keyCode ?: action.defaultKeyCode)
                    FlowCard(
                        icon = Icons.Filled.Keyboard,
                        title = action.label,
                        groupPosition = GroupPosition.fromIndex(index, PlayerControllerActions.ALL.size),
                        trailing = {
                            Text(
                                keyLabel,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.width(Tokens.SpaceSm))
                            TextButton(onClick = { onRemap(action) }) { Text("Remap") }
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun DoneStep(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            Icons.Outlined.CheckCircle,
            contentDescription = null,
            modifier = Modifier.size(Tokens.AvatarXl),
            tint = MaterialTheme.colorScheme.primary,
        )
        Spacer(Modifier.height(Tokens.SpaceLg))
        Text(
            "All set up!",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(Tokens.SpaceMd))
        Text(
            "You can log into your sources and start browsing.\nAnd do look around in the settings tab, there are many more things to customize!",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

private data class DualPage(
    val id: String,
    val icon: ImageVector,
    val title: String,
    val description: String,
)

private val dualPageItems =
    listOf(
        // Dash first: the companion's default page order.
        DualPage(
            "dash",
            Icons.Filled.Dashboard,
            "Dash",
            "Top creators, playtime, and unfinished content",
        ),
        DualPage("video", Icons.Filled.PlayArrow, "Video", "Current video and audio controls"),
        DualPage("library", Icons.Filled.QueueMusic, "Library", "Pinned playlists for quick access"),
        DualPage("home", Icons.Filled.Home, "Home", "Recommendations"),
    )
