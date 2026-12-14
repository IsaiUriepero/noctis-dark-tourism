package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Hotel
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Route
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.Destination
import com.example.domain.RouteExpedition
import com.example.ui.components.SafetyProtocolNotice
import com.example.ui.theme.CategoryAtmosphere
import com.example.ui.theme.LocalNoctisTokens

@Composable
fun DestinationDetailScreen(
    destination: Destination,
    isSaved: Boolean,
    onToggleSave: (Destination) -> Unit,
    onAtmosphereEnter: (CategoryAtmosphere) -> Unit,
    onAtmosphereExit: () -> Unit,
    onBack: () -> Unit,
    onStartBooking: (Destination, RouteExpedition?, String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalNoctisTokens.current
    var dossierExpanded by remember(destination.id) { mutableStateOf(false) }

    DisposableEffect(destination.id) {
        onAtmosphereEnter(destination.atmosphere)
        onDispose { onAtmosphereExit() }
    }

    Scaffold(
        containerColor = tokens.surface,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            Surface(
                color = tokens.surfaceElevated,
                border = BorderStroke(1.dp, tokens.outlineHairline),
                tonalElevation = 6.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.padding(end = 12.dp)) {
                        Text(
                            text = stringResource(R.string.expedition_stay_label).uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = tokens.onSurfaceMuted,
                        )
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = "$${destination.startingPackageUsd}",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = tokens.primary,
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = stringResource(R.string.per_package_suffix),
                                style = MaterialTheme.typography.bodySmall,
                                color = tokens.onSurfaceMuted,
                            )
                        }
                    }

                    Button(
                        onClick = { onStartBooking(destination, destination.expeditions.firstOrNull(), null) },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = tokens.primary,
                            contentColor = tokens.onPrimary,
                        ),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("detail_book_cta"),
                    ) {
                        Text(
                            text = stringResource(R.string.configure_booking_cta),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        },
        modifier = modifier.fillMaxSize(),
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState()),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(310.dp),
            ) {
                Image(
                    painter = painterResource(id = destination.documentaryImageRes),
                    contentDescription = destination.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.45f),
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.35f),
                                )
                            )
                        ),
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.48f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                .testTag("detail_back_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                                contentDescription = stringResource(R.string.back_cd),
                                tint = Color.White,
                            )
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.48f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                    ) {
                        IconButton(
                            onClick = { onToggleSave(destination) },
                            modifier = Modifier
                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                .testTag("detail_save_button"),
                        ) {
                            Icon(
                                imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = if (isSaved) "Quitar de guardados" else "Guardar enclave",
                                tint = if (isSaved) tokens.accent else Color.White,
                            )
                        }
                    }
                }
            }

            // Rounded overlapping content sheet
            Surface(
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                color = tokens.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = (-24).dp),
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 760.dp)
                        .align(Alignment.CenterHorizontally)
                        .padding(horizontal = 20.dp, vertical = 22.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                                    text = "${destination.classificationCode} • NIVEL 0${destination.accessProtocolLevel}",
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
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = "${destination.rating} (${destination.reviewCount} expediciones)",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = tokens.onSurface,
                                )
                            }
                        }

                        Text(
                            text = destination.title,
                            style = MaterialTheme.typography.headlineLarge,
                            color = tokens.onSurface,
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.LocationOn,
                                contentDescription = null,
                                tint = tokens.primary,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "${destination.region}, ${destination.country} • ${destination.coordinates}",
                                style = MaterialTheme.typography.bodySmall,
                                color = tokens.onSurfaceMuted,
                            )
                        }
                    }

                    // Amenities / Protocol Highlights chips
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = stringResource(R.string.amenities_section_title),
                            style = MaterialTheme.typography.titleSmall,
                            color = tokens.onSurface,
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            destination.highlights.forEach { highlight ->
                                Surface(
                                    shape = MaterialTheme.shapes.small,
                                    color = tokens.surfaceElevated,
                                    border = BorderStroke(1.dp, tokens.outlineHairline),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.CheckCircle,
                                            contentDescription = null,
                                            tint = tokens.primary,
                                            modifier = Modifier.size(15.dp),
                                        )
                                        Text(
                                            text = highlight,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = tokens.onSurface,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(thickness = 1.dp, color = tokens.outlineHairline)

                    // Dossier with read more / less
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = stringResource(R.string.dossier_section_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = tokens.onSurface,
                        )
                        Text(
                            text = destination.editorialSummary,
                            style = MaterialTheme.typography.bodyMedium,
                            color = tokens.onSurface.copy(alpha = 0.88f),
                        )
                        AnimatedVisibility(visible = dossierExpanded) {
                            Text(
                                text = destination.fieldDossier,
                                style = MaterialTheme.typography.bodyMedium,
                                color = tokens.onSurfaceMuted,
                                modifier = Modifier.padding(top = 6.dp),
                            )
                        }
                        TextButton(
                            onClick = { dossierExpanded = !dossierExpanded },
                            contentPadding = PaddingValues(0.dp),
                        ) {
                            Text(
                                text = if (dossierExpanded) "Leer menos" else "Leer dossier completo",
                                style = MaterialTheme.typography.labelLarge,
                                color = tokens.primary,
                            )
                        }
                    }

                    SafetyProtocolNotice(protocol = destination.safetyProtocol)

                    // Verified Expeditions
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Route,
                                contentDescription = null,
                                tint = tokens.primary,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = stringResource(R.string.verified_routes_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = tokens.onSurface,
                            )
                        }

                        destination.expeditions.forEach { expedition ->
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = tokens.surfaceElevated,
                                border = BorderStroke(1.dp, tokens.outlineHairline),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(MaterialTheme.shapes.medium)
                                    .clickable { onStartBooking(destination, expedition, null) }
                                    .testTag("detail_expedition_${expedition.id}"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f).padding(end = 12.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Text(
                                            text = expedition.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = tokens.onSurface,
                                        )
                                        Text(
                                            text = "Duración: ${expedition.durationHours}h • Máx. ${expedition.maxGroupSize} plazas",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = tokens.onSurfaceMuted,
                                        )
                                        Text(
                                            text = expedition.protocolScope,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = tokens.onSurface.copy(alpha = 0.8f),
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    Text(
                                        text = "$${expedition.priceUsd}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = tokens.primary,
                                    )
                                }
                            }
                        }
                    }

                    // Associated Base Hotels
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Hotel,
                                contentDescription = null,
                                tint = tokens.primary,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = stringResource(R.string.associated_hotels_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = tokens.onSurface,
                            )
                        }

                        destination.nearbyHotels.forEach { hotel ->
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = tokens.surfaceElevated,
                                border = BorderStroke(1.dp, tokens.outlineHairline),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(MaterialTheme.shapes.medium)
                                    .clickable {
                                        onStartBooking(destination, destination.expeditions.firstOrNull(), hotel.id)
                                    }
                                    .testTag("detail_hotel_${hotel.id}"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f).padding(end = 12.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Text(
                                            text = hotel.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = tokens.onSurface,
                                        )
                                        Text(
                                            text = "${hotel.categoryLabel} • ${hotel.distanceKm} km del enclave",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = tokens.onSurfaceMuted,
                                        )
                                        Text(
                                            text = hotel.amenities.joinToString(" • "),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = tokens.primary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    Text(
                                        text = "$${hotel.nightlyRateUsd}/n",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = tokens.onSurface,
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}
