package com.tsutsen.platformplayer.core.datastore.model

import kotlinx.serialization.Serializable

/**
 * One font choice for a typography class.
 *
 * [customFont] is a file name under the app's `theme_fonts/` directory and
 * overrides [family] when the file exists. Both are stored together so a
 * class inherits the whole choice, never a mix of family + file.
 */
@Serializable
data class FontChoice(
    val family: FontFamily = FontFamily.DEFAULT,
    val customFont: String? = null,
)

/**
 * Per-theme typography classes.
 *
 * [body] is the base font used for normal text. [heading] and [small] are
 * optional overrides: `null` means "inherit the resolved body choice", so a
 * theme that only picks one custom font keeps it everywhere (the common
 * case), while a theme can still override headings or small text
 * independently.
 */
@Serializable
data class ThemeFonts(
    /** Base font; null = inherit the app-wide Appearance font. */
    val body: FontChoice? = null,
    /** null = inherit [body]. */
    val heading: FontChoice? = null,
    /** null = inherit [body]. */
    val small: FontChoice? = null,
)

/** Fully resolved choices for the three classes (no nulls). */
data class ResolvedThemeFonts(
    val heading: FontChoice,
    val body: FontChoice,
    val small: FontChoice,
)

/**
 * Resolves the class choices: heading and small inherit the resolved body
 * choice when unset; body inherits the app-wide font when unset.
 */
fun ThemeFonts.resolve(appDefault: FontFamily): ResolvedThemeFonts {
    val bodyChoice = body ?: FontChoice(appDefault)
    return ResolvedThemeFonts(
        heading = heading ?: bodyChoice,
        body = bodyChoice,
        small = small ?: bodyChoice,
    )
}

fun CustomTheme.resolveFonts(appDefault: FontFamily): ResolvedThemeFonts =
    fonts.resolve(appDefault)
