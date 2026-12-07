package com.tsutsen.platformplayer.feature.search.impl

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.DockedSearchBar
import androidx.compose.material3.ExperimentalMaterial3Api
import com.tsutsen.platformplayer.core.designsystem.icon.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.tsutsen.platformplayer.core.ui.R
import com.tsutsen.platformplayer.core.designsystem.theme.BluejayTokens
import com.tsutsen.platformplayer.core.designsystem.theme.Tokens

/**
 * Search field for [SearchScreen] — a verbatim port of PixelPlayer's
 * [DockedSearchBar] (M3 Expressive): rail-toned (surfaceContainer)
 * container, search icon, and a clear button that appears while the
 * query is non-blank.
 *
 * The corner radius follows the user's UI-rounding setting
 * ([BluejayTokens].radius.lg); PixelPlayer hard-codes 28dp.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchBarField(
    value: String,
    onValueChange: (String) -> Unit,
    onSearch: () -> Unit,
    modifier: Modifier = Modifier,
    fieldModifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val tokens = BluejayTokens()
    val inputFieldColors =
        SearchBarDefaults.inputFieldColors(
            focusedTextColor = scheme.onSurface,
            unfocusedTextColor = scheme.onSurface.copy(alpha = 0.8f),
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent,
            cursorColor = scheme.primary,
        )

    DockedSearchBar(
        inputField = {
            SearchBarDefaults.InputField(
                // Fill the bar's width so the trailing clear button sits at
                // the bar's right edge — otherwise the field hugs its 360dp
                // minimum and the button floats mid-bar on wide screens.
                // (InputField still caps it at its native 720dp max.)
                modifier = fieldModifier.fillMaxWidth(),
                query = value,
                onQueryChange = onValueChange,
                onSearch = { onSearch() },
                expanded = false,
                onExpandedChange = {},
                placeholder = {
                    Text(
                        text = stringResource(R.string.search_hint),
                        style = MaterialTheme.typography.bodyLarge,
                        color = scheme.primary,
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = stringResource(R.string.search_cd),
                        tint = scheme.primary,
                        modifier = Modifier.size(Tokens.IconMd),
                    )
                },
                trailingIcon = {
                    if (value.isNotBlank()) {
                        IconButton(
                            onClick = { onValueChange("") },
                            modifier =
                                Modifier
                                    .size(Tokens.TouchTarget)
                                    .clip(CircleShape)
                                    .background(scheme.primaryContainer.copy(alpha = 0.2f)),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.search_clear_cd),
                                tint = scheme.primary,
                            )
                        }
                    }
                },
                colors = inputFieldColors,
            )
        },
        expanded = false,
        onExpandedChange = {},
        modifier = modifier.clip(RoundedCornerShape(tokens.radius.lg)),
        colors =
            SearchBarDefaults.colors(
                // Same tone as the navigation rail, so the field reads as
                // part of the app chrome rather than a colored accent.
                containerColor = scheme.surfaceContainer,
                dividerColor = scheme.primary.copy(alpha = 0.2f),
                inputFieldColors = inputFieldColors,
            ),
        content = {},
    )
}
