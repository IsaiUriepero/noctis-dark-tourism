package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.Destination
import com.example.ui.components.CompactDestinationRowCard
import com.example.ui.components.EditorialMasthead
import com.example.ui.theme.LocalNoctisTokens
import com.example.ui.viewmodel.ArchiveUiState

@Composable
fun SavedScreen(
    uiState: ArchiveUiState,
    isSignedIn: Boolean,
    onToggleSave: (Destination) -> Unit,
    onInspectDestination: (Destination) -> Unit,
    onExploreClick: () -> Unit,
    onAccountClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalNoctisTokens.current
    val saved = uiState.savedDestinations

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(tokens.surface),
    ) {
        EditorialMasthead(
            atmosphere = uiState.effectiveAtmosphere,
            isSignedIn = isSignedIn,
            savedCount = saved.size,
            onSavedClick = {},
            onAccountClick = onAccountClick,
        )

        if (saved.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = tokens.surfaceElevated,
                    border = BorderStroke(1.dp, tokens.outlineHairline),
                    modifier = Modifier.widthIn(max = 520.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = tokens.primary.copy(alpha = 0.12f),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.BookmarkBorder,
                                contentDescription = null,
                                tint = tokens.primary,
                                modifier = Modifier.padding(12.dp).size(26.dp),
                            )
                        }
                        Text(
                            text = stringResource(R.string.saved_empty_title),
                            style = MaterialTheme.typography.headlineMedium,
                            color = tokens.onSurface,
                        )
                        Text(
                            text = stringResource(R.string.saved_empty_body),
                            style = MaterialTheme.typography.bodyMedium,
                            color = tokens.onSurfaceMuted,
                        )
                        Button(
                            onClick = onExploreClick,
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = tokens.primary,
                                contentColor = tokens.onPrimary,
                            ),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("saved_empty_explore_button"),
                        ) {
                            Text(
                                text = stringResource(R.string.itinerary_explore_cta),
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 760.dp)
                    .align(Alignment.CenterHorizontally),
            ) {
                item {
                    Text(
                        text = "${saved.size} ENCLAVES GUARDADOS",
                        style = MaterialTheme.typography.labelMedium,
                        color = tokens.primary,
                    )
                }
                items(saved, key = { it.id }) { destination ->
                    CompactDestinationRowCard(
                        destination = destination,
                        isSaved = true,
                        onToggleSave = onToggleSave,
                        onInspect = onInspectDestination,
                    )
                }
                item { Spacer(modifier = Modifier.height(12.dp)) }
            }
        }
    }
}
