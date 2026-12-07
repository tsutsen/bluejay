package com.tsutsen.platformplayer.core.designsystem.icon

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.Icon as MaterialIcon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontSynthesis
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tsutsen.platformplayer.core.designsystem.R

/**
 * Renders app icons.
 *
 * The default pack draws the bundled Material Symbols **variable** font, so
 * the theme's icon weight is a real `wght` axis change (100–700) rather than a
 * synthetic outline. Icons the font does not cover fall back to their
 * [ImageVector] at the stock weight.
 *
 * A theme can carry an icon weight even when a future icon pack cannot render
 * it: such a pack reports [IconPack.supportsWeight] = false, the theme editor
 * disables the slider and this wrapper skips the weight. The stored value is
 * kept for the next pack that supports it.
 */
interface IconPack {
    /** Stable id stored on the theme; null/reserved ids fall back to Material. */
    val id: String

    /** Name shown in the theme editor's icon-pack picker. */
    val displayName: String

    /** Whether the pack can render [LocalIconWeight]. */
    val supportsWeight: Boolean

    @Composable
    fun Icon(
        imageVector: ImageVector,
        contentDescription: String?,
        modifier: Modifier,
        tint: Color,
    )
}

/**
 * The app's icon pack. Replace the provided value to switch packs; the theme
 * editor and [LocalIconWeight] consumers read [IconPack.supportsWeight] so a
 * static pack degrades gracefully.
 */
val LocalIconPack = staticCompositionLocalOf<IconPack> { MaterialSymbolIconPack }

/** Material Symbols `wght` axis, 100 (thin) .. 700 (bold); 400 = regular. */
val LocalIconWeight = compositionLocalOf { DefaultIconWeight }

const val DefaultIconWeight = 400
const val MinIconWeight = 100
const val MaxIconWeight = 700

/**
 * Drop-in replacement for `androidx.compose.material3.Icon` (image-vector
 * overload). Existing call sites keep working; the active pack decides how the
 * vector is drawn.
 */
@Composable
fun Icon(
    imageVector: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current,
) {
    LocalIconPack.current.Icon(imageVector, contentDescription, modifier, tint)
}

/**
 * Material Symbols variable-font pack. The weight comes from [LocalIconWeight];
 * the fill axis comes from the original vector's variant (`Outlined.` → 0,
 * `Filled.`/`Default.` → 1), so selected/unselected icons keep their look.
 */
internal object MaterialSymbolIconPack : IconPack {
    override val id: String = "material_symbols"
    override val displayName: String = "Material Symbols"
    override val supportsWeight: Boolean = true

    @Composable
    override fun Icon(
        imageVector: ImageVector,
        contentDescription: String?,
        modifier: Modifier,
        tint: Color,
    ) {
        val glyph = remember(imageVector.name) { symbolGlyphFor(imageVector.name) }
        if (glyph == null) {
            // The variable font has no glyph for this vector (plugin/custom
            // icons): keep the exact old rendering.
            MaterialIcon(imageVector, contentDescription, modifier, tint)
            return
        }

        val weight = LocalIconWeight.current.coerceIn(MinIconWeight, MaxIconWeight)
        val family = symbolFamily(weight, glyph.fill)
        val density = LocalDensity.current
        val layoutDirection = LocalLayoutDirection.current
        val semantics =
            if (contentDescription != null) {
                Modifier.semantics {
                    this.contentDescription = contentDescription
                    role = Role.Image
                }
            } else {
                Modifier
            }
        val mirror =
            if (imageVector.autoMirror && layoutDirection == LayoutDirection.Rtl) {
                Modifier.graphicsLayer { scaleX = -1f }
            } else {
                Modifier
            }

        BoxWithConstraints(
            // 24dp only applies when the caller did not size the icon.
            modifier = modifier.then(Modifier.size(24.dp)).then(semantics),
            contentAlignment = Alignment.Center,
        ) {
            val side = iconSide(maxWidth, maxHeight)
            val sideSp = with(density) { side.toSp() }
            Text(
                text = glyph.text,
                // The icon font's ascent+descent is 1.2em: a 1em line box
                // puts the baseline 0.1em below the box, which reads as a
                // low icon. Give the glyph its natural line box and let it
                // center (and overflow the 24dp slot) vertically.
                modifier =
                    mirror
                        .then(
                            Modifier.wrapContentHeight(
                                unbounded = true,
                                align = Alignment.CenterVertically,
                            ),
                        )
                        // The codepoint is private-use; accessibility gets the
                        // icon's contentDescription, never the raw glyph.
                        .clearAndSetSemantics {},
                color = if (tint == Color.Unspecified) Color.Black else tint,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Clip,
                textAlign = TextAlign.Center,
                style =
                    TextStyle(
                        fontFamily = family,
                        fontSize = sideSp,
                        // Material Symbols: ascent 1.1em, descent 0.1em.
                        // Matching that natural line height keeps the glyph's
                        // optical centre on the icon box's centre.
                        lineHeight = sideSp * 1.2f,
                        fontWeight = FontWeight.Normal,
                        fontSynthesis = FontSynthesis.None,
                        letterSpacing = 0.sp,
                        platformStyle = PlatformTextStyle(includeFontPadding = false),
                    ),
            )
        }
    }
}

private fun iconSide(maxWidth: Dp, maxHeight: Dp): Dp {
    val width = maxWidth.value.takeIf { it.isFinite() }
    val height = maxHeight.value.takeIf { it.isFinite() }
    return when {
        width != null && height != null -> minOf(width, height).dp
        width != null -> width.dp
        height != null -> height.dp
        else -> 24.dp
    }
}

/**
 * A font family carrying one weight/fill combination. Variation settings are
 * baked into the font object, so each combination is a distinct family; they
 * are cached process-wide (the slider quantizes to ≤13 weights) instead of
 * creating a typeface per icon.
 */
private val symbolFamilies = HashMap<Int, FontFamily>()

private fun symbolFamily(weight: Int, fill: Boolean): FontFamily {
    val key = weight * 2 + if (fill) 1 else 0
    return symbolFamilies.getOrPut(key) {
        FontFamily(
            Font(
                resId = R.font.material_symbols_rounded,
                weight = FontWeight.Normal,
                variationSettings =
                    FontVariation.Settings(
                        FontVariation.weight(weight),
                        FontVariation.Setting("FILL", if (fill) 1f else 0f),
                    ),
            ),
        )
    }
}

@Immutable
private class Glyph(val text: String, val fill: Boolean)

private fun symbolGlyphFor(vectorName: String): Glyph? {
    val entry = symbolGlyphs[vectorName] ?: symbolGlyphs[vectorName.substringAfterLast('.')]
    return entry?.let { Glyph(String(Character.toChars(it.codepoint)), it.fill) }
}


/**
 * An SVG-derived stroke icon pack (Lucide, Phosphor, Iconoir).
 *
 * The theme's icon weight scales each path's stroke width relative to its
 * stock weight: 100 → 0.6×, 400 → 1.0×, 700 → 1.5×. Fills (in a few icons)
 * are kept as fills. Icons the pack lacks fall back to Material Symbols.
 */
internal class StrokeIconPack(
    override val id: String,
    override val displayName: String,
    private val data: PackData,
) : IconPack {
    override val supportsWeight: Boolean = true

    private val cache = HashMap<Pair<Int, String>, ImageVector>()

    @Composable
    override fun Icon(
        imageVector: ImageVector,
        contentDescription: String?,
        modifier: Modifier,
        tint: Color,
    ) {
        val base = imageVector.name.substringAfterLast('.')
        val paths = data.icons[base] ?: data.icons[imageVector.name]
        if (paths == null) {
            MaterialSymbolIconPack.Icon(imageVector, contentDescription, modifier, tint)
            return
        }
        val weight = LocalIconWeight.current.coerceIn(MinIconWeight, MaxIconWeight)
        val vector =
            // Key by pack id too: the wrapper's call site is shared by every
            // pack implementation, so without it a switch from one stroke
            // pack to another would keep the previous pack's remembered
            // vector (the icon name and weight do not change).
            remember(id, base, weight) {
                cache.getOrPut(weight to base) {
                    buildStrokeVector(imageVector, paths, data, strokeScale(weight))
                }
            }
        MaterialIcon(vector, contentDescription, modifier, tint)
    }
}

/** 100..700 to a stroke multiplier around the pack's stock width (400 = 1×). */
private fun strokeScale(weight: Int): Float =
    if (weight <= DefaultIconWeight) {
        0.6f + (weight - MinIconWeight) / (DefaultIconWeight - MinIconWeight).toFloat() * 0.4f
    } else {
        1f + (weight - DefaultIconWeight) / (MaxIconWeight - DefaultIconWeight).toFloat() * 0.5f
    }

private fun buildStrokeVector(
    source: ImageVector,
    paths: List<PackPath>,
    data: PackData,
    scale: Float,
): ImageVector {
    val builder =
        ImageVector.Builder(
            name = "Pack.${source.name}",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = data.viewport,
            viewportHeight = data.viewport,
            autoMirror = source.autoMirror,
        )
    for (path in paths) {
        val nodes = runCatching { PathParser().parsePathString(path.data).toNodes() }.getOrNull() ?: continue
        builder.addPath(
            pathData = nodes,
            fill = if (path.fill) SolidColor(Color.Black) else null,
            fillAlpha = 1f,
            stroke = if (path.stroke) SolidColor(Color.Black) else null,
            strokeAlpha = 1f,
            strokeLineWidth = if (path.stroke) {
                (if (path.strokeWidth > 0f) path.strokeWidth else data.defaultStroke) * scale
            } else {
                0f
            },
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        )
    }
    return builder.build()
}

/** Packs offered in the theme editor, in display order. */
val bundledIconPacks: List<IconPack> =
    listOf(
        MaterialSymbolIconPack,
        StrokeIconPack("lucide", "Lucide", LucidePackData),
        StrokeIconPack("phosphor", "Phosphor", PhosphorPackData),
        StrokeIconPack("iconoir", "Iconoir", IconoirPackData),
    )

/** Resolve a stored theme pack id; unknown/null falls back to Material. */
fun iconPackFor(id: String?): IconPack =
    bundledIconPacks.firstOrNull { it.id == id } ?: MaterialSymbolIconPack
