package com.tsutsen.platformplayer.core.designsystem.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Centered app-wide loading spinner. Wraps the Material 3 expressive
 * [LoadingIndicator] so screens use the same animated indicator as the rest
 * of the app instead of the legacy circular progress spinner.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun LoadingState(
    modifier: Modifier = Modifier.fillMaxSize(),
    size: Dp = 48.dp,
    color: Color = MaterialTheme.colorScheme.primary,
) {
    Box(modifier, contentAlignment = Alignment.Center) {
        LoadingIndicator(
            modifier = Modifier.size(size),
            color = color,
        )
    }
}

/**
 * Small loading spinner for buttons, sheet headers and other inline spots.
 * Inherits the surrounding content color by default.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun InlineLoadingIndicator(
    modifier: Modifier = Modifier,
    size: Dp = 16.dp,
    color: Color = LocalContentColor.current,
) {
    LoadingIndicator(
        modifier = modifier.size(size),
        color = color,
    )
}
