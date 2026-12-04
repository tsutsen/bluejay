package com.tsutsen.platformplayer.feature.settings.impl

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BorderStyle
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.material.icons.filled.Contrast
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Palette
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import com.tsutsen.platformplayer.core.datastore.model.ThemeThumbnails
import com.tsutsen.platformplayer.core.datastore.model.TintBlendMode
import com.tsutsen.platformplayer.core.designsystem.component.GroupPosition
import com.tsutsen.platformplayer.core.designsystem.component.SettingsOptionCard
import com.tsutsen.platformplayer.core.designsystem.component.SettingsSliderCard
import com.tsutsen.platformplayer.core.designsystem.theme.Tokens
import com.tsutsen.platformplayer.core.ui.LocalThumbnailContrast
import com.tsutsen.platformplayer.core.ui.LocalThumbnailSaturation
import com.tsutsen.platformplayer.core.ui.LocalThumbnailTint
import com.tsutsen.platformplayer.core.ui.LocalThumbnailTintBlendMode
import com.tsutsen.platformplayer.core.ui.LocalThumbnailTintStrength
import com.tsutsen.platformplayer.core.ui.R

/** Blend-mode choices, labelled like the old global Thumbnails section. */
private val tintBlendOptions =
    listOf(
        "Wash" to TintBlendMode.WASH.name,
        "Multiply" to TintBlendMode.MULTIPLY.name,
        "Screen" to TintBlendMode.SCREEN.name,
        "Overlay" to TintBlendMode.OVERLAY.name,
        "Soft light" to TintBlendMode.SOFT_LIGHT.name,
        "Color burn" to TintBlendMode.COLOR_BURN.name,
    )

/**
 * The thumbnail controls that belong to a theme (tint, strength, blend mode,
 * desaturation, contrast) plus the live sample row. Used by the custom theme
 * editor and by the default-theme editor.
 *
 * The sample row is wrapped in the draft composition locals, so every control
 * updates it immediately without touching the global preferences or the rest
 * of the app. The caller decides when to persist [onChange]'s values.
 */
@Composable
internal fun ThemeThumbnailsSection(
    thumbnails: ThemeThumbnails,
    onChange: (ThemeThumbnails) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showTint by remember { mutableStateOf(false) }
    var showBlend by remember { mutableStateOf(false) }
    // Value before the tint dialog opened, so Cancel/dismiss can undo the
    // live preview.
    var tintBefore by remember { mutableStateOf<Long?>(null) }

    CompositionLocalProvider(
        LocalThumbnailTint provides thumbnails.tintArgb?.let { Color(it) },
        LocalThumbnailTintStrength provides thumbnails.tintStrength,
        LocalThumbnailTintBlendMode provides thumbnails.tintBlendMode,
        LocalThumbnailSaturation provides thumbnails.saturation,
        LocalThumbnailContrast provides thumbnails.contrast,
    ) {
        Column(
            modifier = modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(Tokens.SpaceXs),
        ) {
            ThumbnailPreviewRow(groupPosition = GroupPosition.First)
            SettingsOptionCard(
                icon = Icons.Filled.Palette,
                title = stringResource(R.string.settings_tint),
                subtitle = thumbnails.tintArgb?.let { tintPreviewLabel(it) } ?: "None",
                onClick = {
                    tintBefore = thumbnails.tintArgb
                    showTint = true
                },
                groupPosition = GroupPosition.Middle,
            )
            SettingsSliderCard(
                icon = Icons.Filled.BorderStyle,
                title = stringResource(R.string.settings_tint_strength),
                subtitle = stringResource(R.string.settings_how_much_of_the_tint_mixes_into_thumbnails),
                value = thumbnails.tintStrength * 100f,
                valueRange = 0f..100f,
                onValueChange = { onChange(thumbnails.copy(tintStrength = it / 100f)) },
                groupPosition = GroupPosition.Middle,
            )
            SettingsOptionCard(
                icon = Icons.Filled.Layers,
                title = stringResource(R.string.settings_tint_blend_mode),
                subtitle = tintBlendLabel(thumbnails.tintBlendMode),
                onClick = { showBlend = true },
                groupPosition = GroupPosition.Middle,
            )
            SettingsSliderCard(
                icon = Icons.Filled.BrightnessAuto,
                title = stringResource(R.string.settings_desaturate),
                subtitle = stringResource(R.string.settings_color_intensity_of_every_thumbnail),
                value = (1f - thumbnails.saturation) * 100f,
                valueRange = 0f..100f,
                onValueChange = { onChange(thumbnails.copy(saturation = 1f - it / 100f)) },
                groupPosition = GroupPosition.Middle,
            )
            SettingsSliderCard(
                icon = Icons.Filled.Contrast,
                title = stringResource(R.string.settings_thumbnail_contrast),
                subtitle = stringResource(R.string.settings_thumbnail_contrast_desc),
                value = thumbnails.contrast * 100f,
                valueRange = 0f..200f,
                onValueChange = { onChange(thumbnails.copy(contrast = it / 100f)) },
                groupPosition = GroupPosition.Last,
            )
        }
    }

    if (showTint) {
        ThumbnailTintDialog(
            current = thumbnails.tintArgb,
            onPick = { argb ->
                onChange(thumbnails.copy(tintArgb = argb))
                showTint = false
            },
            onPreview = { argb -> onChange(thumbnails.copy(tintArgb = argb)) },
            onDismiss = {
                // Cancel or outside tap: restore the value the dialog opened
                // with (the picker previewed every draft color live).
                if (thumbnails.tintArgb != tintBefore) {
                    onChange(thumbnails.copy(tintArgb = tintBefore))
                }
                showTint = false
            },
        )
    }

    if (showBlend) {
        ChoiceDialog(
            title = stringResource(R.string.settings_tint_blend_mode),
            options = tintBlendOptions,
            selected = thumbnails.tintBlendMode,
            onSelected = { mode ->
                onChange(thumbnails.copy(tintBlendMode = mode))
                showBlend = false
            },
            onDismiss = { showBlend = false },
        )
    }
}
