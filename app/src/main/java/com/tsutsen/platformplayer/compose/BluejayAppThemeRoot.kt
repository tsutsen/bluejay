package com.tsutsen.platformplayer.compose

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.tsutsen.platformplayer.core.data.repository.SettingsRepository
import com.tsutsen.platformplayer.core.datastore.model.AppPreferences
import com.tsutsen.platformplayer.core.datastore.model.FontChoice
import com.tsutsen.platformplayer.core.datastore.model.ResolvedThemeFonts
import com.tsutsen.platformplayer.core.datastore.model.ThemeMode
import com.tsutsen.platformplayer.core.datastore.model.ThemeThumbnails
import com.tsutsen.platformplayer.core.datastore.model.resolve
import com.tsutsen.platformplayer.core.datastore.model.resolveFonts
import com.tsutsen.platformplayer.core.designsystem.icon.DefaultIconWeight
import com.tsutsen.platformplayer.core.designsystem.icon.LocalIconPack
import com.tsutsen.platformplayer.core.designsystem.icon.LocalIconWeight
import com.tsutsen.platformplayer.core.designsystem.icon.iconPackFor
import com.tsutsen.platformplayer.core.designsystem.theme.BluejayTheme
import com.tsutsen.platformplayer.core.designsystem.theme.ThemeEngine
import com.tsutsen.platformplayer.core.ui.LocalThumbnailContrast
import com.tsutsen.platformplayer.core.ui.LocalThumbnailSaturation
import com.tsutsen.platformplayer.core.ui.LocalThumbnailTint
import com.tsutsen.platformplayer.core.ui.LocalThumbnailTintBlendMode
import com.tsutsen.platformplayer.feature.settings.impl.DraftThemePreview
import com.tsutsen.platformplayer.core.ui.LocalThumbnailTintStrength
import java.io.File

/**
 * The single deepened theme root shared by both presentation surfaces
 * (MainActivity on the main display, CompanionPresentation on the second
 * screen): prefs gate, dark-mode resolution, active custom theme, user
 * typography, per-surface skins and the thumbnail filter locals.
 *
 * Every theme feature lands here once — this used to be ~40 near-verbatim
 * lines duplicated between the two roots (same pasted comment included).
 */
@Composable
fun BluejayAppThemeRoot(
    settingsRepository: SettingsRepository,
    content: @Composable (AppPreferences) -> Unit,
) {
    // Gate on the real prefs instead of a default initial: with defaults the
    // first frame renders default tokens and the saved values arrive a frame
    // later — radius springs then animate default→saved and overshoot into
    // negative corner radii, which is fatal.
    val prefsState = settingsRepository.preferences.collectAsState(initial = null)
    val p = prefsState.value ?: return
    val darkTheme =
        when (p.appearance.themeMode) {
            ThemeMode.LIGHT -> false
            ThemeMode.DARK -> true
            ThemeMode.AUTO -> isSystemInDarkTheme()
        }
    val appearance = p.appearance
    val activeTheme = appearance.customThemes.firstOrNull { it.id == appearance.activeThemeId }
    val customSchemes =
        remember(activeTheme) {
            activeTheme?.let {
                ThemeEngine.generate(
                    it.primary,
                    it.secondary,
                    it.tertiary,
                    it.paletteStyle,
                    background = it.background,
                    contrast = it.contrast,
                )
            }
        }
    // Live theme-editor preview: while the editor sheet is open it pushes the
    // draft scheme/typography/shape here. Everything is snapshot-tracked, so
    // each change recomposes the whole tree instantly.
    val previewActive = DraftThemePreview.active
    // While the editor sheet is open, the Light/Dark sample cards pick the
    // side the app behind the sheet renders with. Default to the app's own
    // mode so opening the editor never flips a dark app to light (or vice
    // versa); the choice is temporary and cleared when the sheet closes.
    val effectiveDark =
        if (previewActive) DraftThemePreview.previewDark ?: darkTheme else darkTheme
    val effectiveSchemes =
        if (previewActive) {
            DraftThemePreview.light?.let { l -> DraftThemePreview.dark?.let { d -> l to d } }
        } else {
            customSchemes?.let { it.light to it.dark }
        }
    // Typography, shape and dynamic color are per-theme too; the editor
    // previews its draft values over the active theme while the sheet is
    // open. Font size stays a single app-wide preference.
    val appDefaultFont = appearance.fontFamily
    val themeFonts =
        remember(activeTheme, appDefaultFont) {
            activeTheme?.resolveFonts(appDefaultFont)
                ?: ResolvedThemeFonts(
                    heading = FontChoice(appDefaultFont),
                    body = FontChoice(appDefaultFont),
                    small = FontChoice(appDefaultFont),
                )
        }
    val draftFonts = DraftThemePreview.fonts
    val effectiveFonts =
        remember(previewActive, draftFonts, themeFonts, appDefaultFont) {
            if (previewActive && draftFonts != null) {
                draftFonts.resolve(appDefaultFont)
            } else {
                themeFonts
            }
        }
    val themeRounding = activeTheme?.uiRounding ?: appearance.uiRounding
    val themeDynamicColor = activeTheme?.dynamicColor ?: appearance.dynamicColor
    val effectiveRounding =
        if (previewActive) DraftThemePreview.uiRounding ?: themeRounding else themeRounding
    // Icon weight is per-theme too; the editor previews its draft over the
    // active theme while the sheet is open.
    val themeIconWeight = activeTheme?.iconWeight ?: DefaultIconWeight
    val effectiveIconWeight =
        if (previewActive) DraftThemePreview.iconWeight ?: themeIconWeight else themeIconWeight
    val themeIconPack = activeTheme?.iconPack
    val effectiveIconPack =
        if (previewActive) DraftThemePreview.iconPack ?: themeIconPack else themeIconPack
    val effectiveDynamicColor =
        if (previewActive) {
            DraftThemePreview.dynamicColor ?: themeDynamicColor
        } else {
            themeDynamicColor
        }
    // Theme fonts may reference user-picked files in app storage. Load each
    // distinct file once; a missing/unreadable file falls back to its family.
    val context = LocalContext.current
    val customFontNames =
        remember(effectiveFonts) {
            listOfNotNull(
                effectiveFonts.heading.customFont,
                effectiveFonts.body.customFont,
                effectiveFonts.small.customFont,
            ).distinct()
        }
    val customFontFamilies =
        remember(context, customFontNames) {
            customFontNames.associateWith { name ->
                loadCustomFontFamily(File(context.filesDir, "theme_fonts/$name").absolutePath)
            }
        }
    val appTypography =
        remember(effectiveFonts, appearance.fontSizeScale, customFontFamilies) {
            buildAppTypography(effectiveFonts, appearance.fontSizeScale, customFontFamilies)
        }
    val surfaceSkins = rememberSurfaceSkins(appearance)
    // Thumbnail customization is per-theme now. The default theme (and old
    // custom themes saved before thumbnails were per-theme) use the built-in
    // defaults — never the retired global thumbnail prefs, which would leak
    // an old tint onto the untouched default theme.
    val thumbnails = activeTheme?.thumbnails ?: ThemeThumbnails()

    CompositionLocalProvider(
        LocalIconPack provides iconPackFor(effectiveIconPack),
        LocalIconWeight provides effectiveIconWeight,
        // The tint color is normalized opaque: how much mixes in is the
        // strength pref, not whatever alpha an old picker baked in.
        LocalThumbnailTint provides thumbnails.tintArgb?.let { Color(it).copy(alpha = 1f) },
        LocalThumbnailTintStrength provides thumbnails.tintStrength,
        LocalThumbnailTintBlendMode provides thumbnails.tintBlendMode,
        LocalThumbnailSaturation provides thumbnails.saturation,
        LocalThumbnailContrast provides thumbnails.contrast,
    ) {
        BluejayTheme(
            darkTheme = effectiveDark,
            dynamicColor = effectiveDynamicColor,
            uiRounding = effectiveRounding,
            // A theme that opts into dynamic color ignores its custom palette;
            // otherwise the generated pair is (light, dark).
            colorScheme =
                if (effectiveDynamicColor) {
                    null
                } else {
                    effectiveSchemes?.let { if (effectiveDark) it.second else it.first }
                },
            typography = appTypography,
            surfaceSkins = surfaceSkins,
        ) {
            content(p)
        }
    }
}
