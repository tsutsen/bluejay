package com.tsutsen.platformplayer.feature.settings.impl

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.tsutsen.platformplayer.core.datastore.model.ThemeFonts

/**
 * Process-wide holder for the theme editor's live preview: while the editor
 * sheet is open, [active] is true and [light]/[dark] carry the scheme built
 * from the current draft values. The app theme root ([com.tsutsen.platformplayer.compose.BluejayAppThemeRoot])
 * reads these to override the active color scheme so the settings screen
 * behind the sheet re-renders as colors/styles change.
 *
 * Only the color scheme is overridden — typography, dynamic-color flag and
 * per-surface skins keep coming from prefs, so the preview shows the draft
 * palette on the real app chrome without faking the rest.
 *
 * Lifecycle is owned by the editor composable: it activates on entering
 * composition (sheet opens), refreshes on every draft change and deactivates
 * on disposal (sheet dismissed OR saved), so nothing leaks after the sheet
 * closes.
 */
object DraftThemePreview {
    var active by mutableStateOf(false)
        private set

    var light by mutableStateOf<ColorScheme?>(null)
        private set

    var dark by mutableStateOf<ColorScheme?>(null)
        private set

    /**
     * Which side of the preview the app chrome behind the sheet should use.
     * Null = follow the app's current ThemeMode (light/dark/system); the
     * editor initialises it from that mode and the Light/Dark sample cards
     * flip it while the sheet is open. Never persisted.
     */
    var previewDark by mutableStateOf<Boolean?>(null)
        private set

    /** Draft typography/shape while the editor is open (never persisted). */
    var fonts by mutableStateOf<ThemeFonts?>(null)
        private set

    var uiRounding by mutableStateOf<Int?>(null)
        private set

    var dynamicColor by mutableStateOf<Boolean?>(null)
        private set

    /** Draft icon weight (Material Symbols wght) while the editor is open. */
    var iconWeight by mutableStateOf<Int?>(null)
        private set

    /** Draft icon pack id while the editor is open. */
    var iconPack by mutableStateOf<String?>(null)
        private set

    /** Editor activates + pushes a snapshot; called on every draft change. */
    fun update(
        light: ColorScheme?,
        dark: ColorScheme?,
        fonts: ThemeFonts? = null,
        uiRounding: Int? = null,
        dynamicColor: Boolean? = null,
        iconWeight: Int? = null,
        iconPack: String? = null,
    ) {
        this.light = light
        this.dark = dark
        this.fonts = fonts
        this.uiRounding = uiRounding
        this.dynamicColor = dynamicColor
        this.iconWeight = iconWeight
        this.iconPack = iconPack
        active = true
    }

    /** Light/Dark sample tap: switch the live preview temporarily. */
    fun setPreviewDark(dark: Boolean) {
        previewDark = dark
    }

    /** Editor clears on disposal (dismiss or save). */
    fun clear() {
        active = false
        light = null
        dark = null
        previewDark = null
        fonts = null
        uiRounding = null
        dynamicColor = null
        iconWeight = null
        iconPack = null
    }
}
