package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Hotel
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Route
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.Destination
import com.example.domain.HotelStay
import com.example.domain.RouteExpedition
import com.example.ui.components.CategoryAtmosphereBar
import com.example.ui.components.EditorialMasthead
import com.example.ui.theme.CategoryAtmosphere
import com.example.ui.theme.LocalNoctisTokens
import com.example.ui.viewmodel.ArchiveUiState
import com.example.ui.viewmodel.CatalogMode

@Composable
fun RoutesScreen(
    uiState: ArchiveUiState,
    isSignedIn: Boolean,
    onSelectCategory: (CategoryAtmosphere) -> Unit,
    onSelectCatalogMode: (CatalogMode) -> Unit,
    onToggleProtocolLevel: (Int?) -> Unit,
    onInspectDestination: (Destination) -> Unit,
    onReserveExpedition: (Destination, RouteExpedition) -> Unit,
    onReserveFromHotel: (Destination) -> Unit,
    onSavedClick: () -> Unit,
    onAccountClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalNoctisTokens.current
    val expeditions = uiState.filteredExpeditions
    val hotels = uiState.filteredHotels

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

        // Segmented toggle: Expediciones | Estancias Base
        Surface(
            shape = CircleShape,
            color = tokens.surfaceVariant,
            border = BorderStroke(1.dp, tokens.outlineHairline),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 4.dp),
        ) {
            Row(modifier = Modifier.padding(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                CatalogMode.entries.forEach { mode ->
                    val selected = uiState.catalogMode == mode
                    Surface(
                        shape = CircleShape,
                        color = if (selected) tokens.primary else tokens.surfaceVariant,
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(CircleShape)
                            .clickable { onSelectCatalogMode(mode) }
                            .testTag("catalog_mode_${mode.name.lowercase()}"),
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 12.dp, horizontal = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = if (mode == CatalogMode.EXPEDITIONS) Icons.Outlined.Route else Icons.Outlined.Hotel,
                                contentDescription = null,
                                tint = if (selected) tokens.onPrimary else tokens.onSurfaceMuted,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.size(6.dp))
                            Text(
                                text = mode.labelEs,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) tokens.onPrimary else tokens.onSurfaceMuted,
                            )
                        }
                    }
                }
            }
        }

        CategoryAtmosphereBar(
            selectedAtmosphere = uiState.activeFilter,
            onSelectAtmosphere = onSelectCategory,
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf<Int?>(null, 1, 2, 3, 4).forEach { level ->
                val active = uiState.protocolLevelFilter == level
                Surface(
                    shape = CircleShape,
                    color = if (active) tokens.primary.copy(alpha = 0.16f) else tokens.surfaceElevated,
                    border = BorderStroke(1.dp, if (active) tokens.primary else tokens.outlineHairline),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(CircleShape)
                        .clickable { onToggleProtocolLevel(level) }
                        .testTag("protocol_filter_${level ?: "all"}"),
                ) {
                    Text(
                        text = if (level == null) "Todos los niveles" else "Nivel 0$level",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (active) tokens.primary else tokens.onSurfaceMuted,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                    )
                }
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
                .align(Alignment.CenterHorizontally),
        ) {
            if (uiState.catalogMode == CatalogMode.EXPEDITIONS) {
                items(expeditions, key = { it.second.id }) { (destination, expedition) ->
                    CatalogExpeditionCard(
                        destination = destination,
                        expedition = expedition,
                        onInspectDestination = { onInspectDestination(destination) },
                        onReserveExpedition = { onReserveExpedition(destination, expedition) },
                    )
                }
            } else {
                items(hotels, key = { it.second.id }) { (destination, hotel) ->
                    CatalogHotelCard(
                        destination = destination,
                        hotel = hotel,
                        onInspectDestination = { onInspectDestination(destination) },
                        onReserve = { onReserveFromHotel(destination) },
                    )
                }
            }
            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun CatalogExpeditionCard(
    destination: Destination,
    expedition: RouteExpedition,
    onInspectDestination: () -> Unit,
    onReserveExpedition: () -> Unit,
) {
    val tokens = LocalNoctisTokens.current
    Surface(
        shape = MaterialTheme.shapes.large,
        color = tokens.surfaceElevated,
        border = BorderStroke(1.dp, tokens.outlineHairline),
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = CircleShape,
                    color = tokens.primary.copy(alpha = 0.14f),
                ) {
                    Text(
                        text = "${destination.classificationCode} • ${destination.title}",
                        style = MaterialTheme.typography.labelSmall,
                        color = tokens.primary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
                Text(
                    text = "NIVEL 0${destination.accessProtocolLevel}",
                    style = MaterialTheme.typography.labelSmall,
                    color = tokens.onSurfaceMuted,
                )
            }

            Text(
                text = expedition.name,
                style = MaterialTheme.typography.titleLarge,
                color = tokens.onSurface,
            )

            Text(
                text = expedition.protocolScope,
                style = MaterialTheme.typography.bodyMedium,
                color = tokens.onSurface.copy(alpha = 0.85f),
            )

            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Schedule,
                        contentDescription = null,
                        tint = tokens.onSurfaceMuted,
                        modifier = Modifier.size(15.dp),
                    )
                    Text(
                        text = "${expedition.durationHours}h de campo",
                        style = MaterialTheme.typography.bodySmall,
                        color = tokens.onSurfaceMuted,
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Group,
                        contentDescription = null,
                        tint = tokens.onSurfaceMuted,
                        modifier = Modifier.size(15.dp),
                    )
                    Text(
                        text = "Máx. ${expedition.maxGroupSize} plazas",
                        style = MaterialTheme.typography.bodySmall,
                        color = tokens.onSurfaceMuted,
                    )
                }
            }

            Text(
                text = "Acreditación: ${expedition.guideCredential}",
                style = MaterialTheme.typography.labelSmall,
                color = tokens.onSurfaceMuted,
            )

            HorizontalDivider(thickness = 1.dp, color = tokens.outlineHairline)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "TARIFA DE EXPEDICIÓN",
                        style = MaterialTheme.typography.labelSmall,
                        color = tokens.onSurfaceMuted,
                    )
                    Text(
                        text = "$${expedition.priceUsd} USD",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = tokens.onSurface,
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onInspectDestination,
                        shape = CircleShape,
                        border = BorderStroke(1.dp, tokens.outlineHairline),
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                    ) {
                        Text(
                            text = "Enclave",
                            style = MaterialTheme.typography.labelLarge,
                            color = tokens.onSurface,
                        )
                    }
                    Button(
                        onClick = onReserveExpedition,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = tokens.primary,
                            contentColor = tokens.onPrimary,
                        ),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("reserve_route_${expedition.id}"),
                    ) {
                        Text(
                            text = "Reservar",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CatalogHotelCard(
    destination: Destination,
    hotel: HotelStay,
    onInspectDestination: () -> Unit,
    onReserve: () -> Unit,
) {
    val tokens = LocalNoctisTokens.current
    Surface(
        shape = MaterialTheme.shapes.large,
        color = tokens.surfaceElevated,
        border = BorderStroke(1.dp, tokens.outlineHairline),
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = CircleShape,
                    color = tokens.surfaceVariant,
                ) {
                    Text(
                        text = hotel.categoryLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = tokens.primary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        tint = tokens.statusWarning,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = "${hotel.rating}",
                        style = MaterialTheme.typography.labelMedium,
                        color = tokens.onSurface,
                    )
                }
            }

            Text(
                text = hotel.name,
                style = MaterialTheme.typography.titleLarge,
                color = tokens.onSurface,
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.LocationOn,
                    contentDescription = null,
                    tint = tokens.onSurfaceMuted,
                    modifier = Modifier.size(14.dp),
                )
                Text(
                    text = "${destination.title} • a ${hotel.distanceKm} km del enclave",
                    style = MaterialTheme.typography.bodySmall,
                    color = tokens.onSurfaceMuted,
                )
            }

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                hotel.amenities.forEach { amenity ->
                    Surface(
                        shape = CircleShape,
                        color = tokens.surfaceVariant.copy(alpha = 0.7f),
                    ) {
                        Text(
                            text = amenity,
                            style = MaterialTheme.typography.labelSmall,
                            color = tokens.onSurface,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        )
                    }
                }
            }

            HorizontalDivider(thickness = 1.dp, color = tokens.outlineHairline)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "ESTANCIA BASE",
                        style = MaterialTheme.typography.labelSmall,
                        color = tokens.onSurfaceMuted,
                    )
                    Text(
                        text = "$${hotel.nightlyRateUsd}/noche",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = tokens.onSurface,
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onInspectDestination,
                        shape = CircleShape,
                        border = BorderStroke(1.dp, tokens.outlineHairline),
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                    ) {
                        Text(
                            text = "Enclave",
                            style = MaterialTheme.typography.labelLarge,
                            color = tokens.onSurface,
                        )
                    }
                    Button(
                        onClick = onReserve,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = tokens.primary,
                            contentColor = tokens.onPrimary,
                        ),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("reserve_hotel_${hotel.id}"),
                    ) {
                        Text(
                            text = "Reservar",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        }
    }
}
