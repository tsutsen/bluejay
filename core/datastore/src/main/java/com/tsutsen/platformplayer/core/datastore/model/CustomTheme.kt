package com.tsutsen.platformplayer.core.datastore.model

import kotlinx.serialization.Serializable

/**
 * A user-created theme: a few key colors that [com.tsutsen.platformplayer.core.designsystem.theme.ThemeEngine]
 * expands into a full light + dark Material 3 [androidx.compose.material3.ColorScheme].
 *
 * Stored compactly (name + source colors + palette style) — the scheme is
 * regenerated on demand, so themes stay a small list, not a blob cache.
 */
@Serializable
data class CustomTheme(
    val id: String,
    val name: String,
    val primary: Int,
    val secondary: Int? = null,
    val tertiary: Int? = null,
    /** Optional surface tint: when set, light+dark neutral palettes take this color's hue at low chroma. */
    val background: Int? = null,
    val paletteStyle: PaletteStyle = PaletteStyle.TONAL_SPOT,
    /**
     * Contrast refinement, -1..1 per the material-color-utilities spec:
     * -1 = minimum, 0 = standard (as specced), 1 = maximum. Adjusts the
     * per-role contrast curves, so text-on-container pairs get bolder or
     * softer while the palette itself stays the same.
     */
    val contrast: Float = 0f,
    /**
     * Per-surface overrides (Settings > Themes > editor > Custom tab): color,
     * outline and texture slots layered over this theme's generated scheme.
     */
    val surfaceStyles: Map<String, SurfaceStyle> = emptyMap(),
    /**
     * Thumbnail treatment saved with the theme (tint, strength, blend mode,
     * desaturation, contrast). Null on themes created before thumbnails were
     * per-theme — those inherit the app's default-theme values.
     */
    val thumbnails: ThemeThumbnails? = null,
    /**
     * Per-theme typography, shape and dynamic-color flag (the theme editor's
     * Font/Shape/dynamic color controls). Null on themes saved before these
     * were per-theme — those inherit the default theme's values.
     */
    val fontFamily: FontFamily? = null,
    /** 0..200 UI rounding (100 = shipped radii), same scale as Appearance. */
    val uiRounding: Int? = null,
    /** Material You wallpaper colors; null = inherit the app default. */
    val dynamicColor: Boolean? = null,
    /**
     * User-picked font file (name under the app's `theme_fonts/` dir). When
     * set it overrides [fontFamily]; exports embed the font bytes so the
     * theme stays portable.
     */
    val customFont: String? = null,
)

/**
 * Thumbnail pipeline settings owned by a [CustomTheme]. Mirrors the
 * AppearancePreferences fields of the same names; the default theme keeps
 * using those global prefs.
 */
@Serializable
data class ThemeThumbnails(
    /** Opaque ARGB tint; null = none. */
    val tintArgb: Long? = null,
    /** Share of the tint mixed into the image, 0..1. */
    val tintStrength: Float = 0.35f,
    /** [TintBlendMode] name. */
    val tintBlendMode: String = TintBlendMode.WASH.name,
    /** 1 = full color, 0 = grayscale. */
    val saturation: Float = 1f,
    /** 1 = neutral, 0 = flat gray, 2 = high contrast. */
    val contrast: Float = 1f,
)

/** The default theme's thumbnail values, stored in [AppearancePreferences]. */
fun AppearancePreferences.toThemeThumbnails(): ThemeThumbnails =
    ThemeThumbnails(
        tintArgb = thumbnailTintArgb,
        tintStrength = thumbnailTintStrength,
        tintBlendMode = thumbnailTintBlendMode,
        saturation = thumbnailSaturation,
        contrast = thumbnailContrast,
    )

/**
 * Which algorithm derives the 40 scheme roles from the source palettes —
 * same family as the Material color-utilities generators (PixelPlayer uses
 * the same set).
 */
@Serializable
enum class PaletteStyle {
    TONAL_SPOT,
    VIBRANT,
    EXPRESSIVE,
    FRUIT_SALAD,
}
