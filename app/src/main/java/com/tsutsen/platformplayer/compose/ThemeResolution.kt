package com.tsutsen.platformplayer.compose

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.material3.Typography
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import java.io.File
import com.tsutsen.platformplayer.R
import com.tsutsen.platformplayer.core.datastore.model.AppearancePreferences
import com.tsutsen.platformplayer.core.datastore.model.CustomTheme
import com.tsutsen.platformplayer.core.datastore.model.FontChoice
import com.tsutsen.platformplayer.core.datastore.model.ResolvedThemeFonts
import com.tsutsen.platformplayer.core.datastore.model.FontFamily as FontFamilyPref
import com.tsutsen.platformplayer.core.designsystem.theme.BluejayTypography
import com.tsutsen.platformplayer.core.designsystem.theme.SurfaceSkin

/** The bundled Inter set (app/src/main/res/font), wired to FontWeight slots. */
val AppInterFontFamily =
    FontFamily(
        Font(R.font.inter_thin, FontWeight.Thin),
        Font(R.font.inter_extra_light, FontWeight.ExtraLight),
        Font(R.font.inter_light, FontWeight.Light),
        Font(R.font.inter_regular, FontWeight.Normal),
        Font(R.font.inter_medium, FontWeight.Medium),
        Font(R.font.inter_semibold, FontWeight.SemiBold),
        Font(R.font.inter_bold, FontWeight.Bold),
        Font(R.font.inter_extra_bold, FontWeight.ExtraBold),
        Font(R.font.inter_black, FontWeight.Black),
    )

/**
 * Loads a user-picked font file (a theme's `customFont`) as a Compose family.
 * Null when the file is missing or unreadable, so the caller can fall back to
 * the bundled font choice.
 */
fun loadCustomFontFamily(path: String?): FontFamily? =
    path?.let { p ->
        val file = File(p)
        if (!file.isFile) {
            null
        } else {
            runCatching { FontFamily(Font(file)) }.getOrNull()
        }
    }

/**
 * The app typography for the resolved class fonts + size scale.
 *
 * Heading covers `display*`, `headline*` and `title*`; body covers
 * `bodyLarge`/`bodyMedium`; small covers `bodySmall` and `label*`. A custom
 * font file in [ResolvedThemeFonts] wins over the bundled family; a missing
 * file falls back to that family. Returns the stock [BluejayTypography]
 * untouched when everything resolves to the system font at 100% scale.
 */
fun buildAppTypography(
    fonts: ResolvedThemeFonts,
    fontSizeScale: Float,
    /** Loaded custom font families, keyed by theme_fonts/ file name. */
    customFamilies: Map<String, FontFamily?> = emptyMap(),
): Typography {
    val heading = fonts.heading.toFontFamily(customFamilies)
    val body = fonts.body.toFontFamily(customFamilies)
    val small = fonts.small.toFontFamily(customFamilies)
    val scale = fontSizeScale.coerceIn(0.7f, 1.6f)
    if (heading == FontFamily.Default && body == FontFamily.Default && small == FontFamily.Default && scale == 1f) {
        return BluejayTypography
    }

    fun TextStyle.scaled(family: FontFamily): TextStyle =
        copy(
            fontFamily = family,
            fontSize = (fontSize.value * scale).sp,
            lineHeight = (lineHeight.value * scale).sp,
        )

    return Typography(
        displayLarge = BluejayTypography.displayLarge.scaled(heading),
        displayMedium = BluejayTypography.displayMedium.scaled(heading),
        displaySmall = BluejayTypography.displaySmall.scaled(heading),
        headlineLarge = BluejayTypography.headlineLarge.scaled(heading),
        headlineMedium = BluejayTypography.headlineMedium.scaled(heading),
        headlineSmall = BluejayTypography.headlineSmall.scaled(heading),
        titleLarge = BluejayTypography.titleLarge.scaled(heading),
        titleMedium = BluejayTypography.titleMedium.scaled(heading),
        titleSmall = BluejayTypography.titleSmall.scaled(heading),
        bodyLarge = BluejayTypography.bodyLarge.scaled(body),
        bodyMedium = BluejayTypography.bodyMedium.scaled(body),
        bodySmall = BluejayTypography.bodySmall.scaled(small),
        labelLarge = BluejayTypography.labelLarge.scaled(small),
        labelMedium = BluejayTypography.labelMedium.scaled(small),
        labelSmall = BluejayTypography.labelSmall.scaled(small),
    )
}

/** Resolves one class choice: a loaded custom file first, then the family. */
private fun FontChoice.toFontFamily(customFamilies: Map<String, FontFamily?>): FontFamily {
    customFont?.let { name -> customFamilies[name] }?.let { return it }
    return when (family) {
        // Roboto IS the system default; Open Sans is not bundled — the
        // system sans-serif is the closest available.
        FontFamilyPref.DEFAULT, FontFamilyPref.ROBOTO, FontFamilyPref.OPEN_SANS -> FontFamily.Default
        FontFamilyPref.INTER -> AppInterFontFamily
    }
}

/**
 * Per-surface skins of the ACTIVE theme (surface styles are per-theme, not a
 * global layer): color + outline overrides, plus textures decoded from the
 * files the theme editor copied into app storage (downsampled to ≤ 640px).
 */
@Composable
fun rememberSurfaceSkins(appearance: AppearancePreferences): Map<String, SurfaceSkin> {
    val activeTheme = appearance.customThemes.firstOrNull { it.id == appearance.activeThemeId }
    return remember(activeTheme) { buildSurfaceSkins(activeTheme) }
}

fun buildSurfaceSkins(activeTheme: CustomTheme?): Map<String, SurfaceSkin> =
    (activeTheme?.surfaceStyles ?: emptyMap()).mapValues { (_, style) ->
        SurfaceSkin(
            color = style.colorArgb?.let { Color(it) },
            outlineColor = style.outlineColorArgb?.let { Color(it) },
            outlineWidth = style.outlineWidthDp?.let { Dp(it) },
            texture = style.texturePath?.let { decodeTexture(it) },
            contentColor = style.textColorArgb?.let { Color(it) },
        )
    }

/** Max decoded texture edge in px — wallpapers tile, they don't need detail. */
private const val TEXTURE_MAX_EDGE = 640

private fun decodeTexture(path: String): ImageBitmap? =
    runCatching {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        var sample = 1
        while (bounds.outWidth / (sample * 2) >= TEXTURE_MAX_EDGE &&
            bounds.outHeight / (sample * 2) >= TEXTURE_MAX_EDGE
        ) {
            sample *= 2
        }
        BitmapFactory
            .decodeFile(path, BitmapFactory.Options().apply { inSampleSize = sample })
            ?.asImageBitmap()
    }.getOrNull()
