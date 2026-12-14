package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.Destination
import com.example.ui.components.ArchiveFilterBottomSheet
import com.example.ui.components.CategoryAtmosphereBar
import com.example.ui.components.CompactDestinationRowCard
import com.example.ui.components.EditorialMasthead
import com.example.ui.components.FeaturedDestinationCarouselCard
import com.example.ui.components.PillSearchBar
import com.example.ui.theme.CategoryAtmosphere
import com.example.ui.theme.LocalNoctisTokens
import com.example.ui.viewmodel.ArchiveSortOrder
import com.example.ui.viewmodel.ArchiveUiState

@Composable
fun ExploreScreen(
    uiState: ArchiveUiState,
    isSignedIn: Boolean,
    onSelectCategory: (CategoryAtmosphere) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onApplyFilters: (CategoryAtmosphere, Int?, Int, ArchiveSortOrder) -> Unit,
    onResetFilters: () -> Unit,
    onToggleSave: (Destination) -> Unit,
    onInspectDestination: (Destination) -> Unit,
    onSeeCatalogClick: () -> Unit,
    onSavedClick: () -> Unit,
    onAccountClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalNoctisTokens.current
    val destinations = uiState.filteredDestinations
    var showFilterSheet by remember { mutableStateOf(false) }

    if (showFilterSheet) {
        ArchiveFilterBottomSheet(
            uiState = uiState,
            onDismiss = { showFilterSheet = false },
            onReset = onResetFilters,
            onApply = onApplyFilters,
        )
    }

    val carouselState = rememberLazyListState()
    val snapBehavior = rememberSnapFlingBehavior(lazyListState = carouselState)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(tokens.surface),
    ) {
        EditorialMasthead(
            atmosphere = uiState.effectiveAtmosphere,
            isSignedIn = isSignedIn,
            savedCount = uiState.savedIds.size,
            onSavedClick = onSavedClick,
            onAccountClick = onAccountClick,
        )

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isWide = maxWidth >= 680.dp

            LazyColumn(
                contentPadding = PaddingValues(bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 1040.dp)
                    .align(Alignment.TopCenter),
            ) {
                item {
                    PillSearchBar(
                        query = uiState.searchQuery,
                        activeFilterCount = uiState.activeFilterCount,
                        onQueryChange = onSearchQueryChange,
                        onOpenFilters = { showFilterSheet = true },
                        modifier = Modifier.padding(horizontal = 20.dp),
                    )
                }

                item {
                    CategoryAtmosphereBar(
                        selectedAtmosphere = uiState.activeFilter,
                        onSelectAtmosphere = onSelectCategory,
                    )
                }

                if (destinations.isEmpty()) {
                    item {
                        Surface(
                            shape = MaterialTheme.shapes.large,
                            color = tokens.surfaceElevated,
                            border = BorderStroke(1.dp, tokens.outlineHairline),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 16.dp),
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text(
                                    text = "Sin resultados en el archivo",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = tokens.onSurface,
                                )
                                Text(
                                    text = "Ningún enclave coincide con tu búsqueda o presupuesto máximo actual. Restablece los filtros para explorar todo el catálogo.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = tokens.onSurfaceMuted,
                                )
                                TextButton(onClick = {
                                    onSearchQueryChange("")
                                    onResetFilters()
                                }) {
                                    Text(
                                        text = stringResource(R.string.reset_filters_cta),
                                        color = tokens.primary,
                                    )
                                }
                            }
                        }
                    }
                } else {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text(
                                    text = stringResource(R.string.featured_section_title),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = tokens.onSurface,
                                )
                                Text(
                                    text = uiState.activeFilter.atmosphereTag,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = tokens.primary,
                                )
                            }
                            TextButton(onClick = onSeeCatalogClick) {
                                Text(
                                    text = stringResource(R.string.see_all_cta),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = tokens.primary,
                                )
                            }
                        }
                    }

                    item {
                        LazyRow(
                            state = carouselState,
                            flingBehavior = snapBehavior,
                            contentPadding = PaddingValues(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            items(destinations, key = { "carousel_${it.id}" }) { destination ->
                                FeaturedDestinationCarouselCard(
                                    destination = destination,
                                    isSaved = destination.id in uiState.savedIds,
                                    onToggleSave = onToggleSave,
                                    onInspect = onInspectDestination,
                                )
                            }
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 20.dp, end = 20.dp, top = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = stringResource(R.string.recommended_section_title),
                                style = MaterialTheme.typography.titleLarge,
                                color = tokens.onSurface,
                            )
                            Text(
                                text = "${destinations.size} disponibles",
                                style = MaterialTheme.typography.labelSmall,
                                color = tokens.onSurfaceMuted,
                            )
                        }
                    }

                    if (isWide) {
                        val rows = destinations.chunked(2)
                        items(rows) { pair ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp),
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                pair.forEach { dest ->
                                    Box(modifier = Modifier.weight(1f)) {
                                        CompactDestinationRowCard(
                                            destination = dest,
                                            isSaved = dest.id in uiState.savedIds,
                                            onToggleSave = onToggleSave,
                                            onInspect = onInspectDestination,
                                        )
                                    }
                                }
                                if (pair.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    } else {
                        items(destinations, key = { "row_${it.id}" }) { destination ->
                            CompactDestinationRowCard(
                                destination = destination,
                                isSaved = destination.id in uiState.savedIds,
                                onToggleSave = onToggleSave,
                                onInspect = onInspectDestination,
                                modifier = Modifier.padding(horizontal = 20.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
