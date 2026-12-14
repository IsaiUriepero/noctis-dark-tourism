package com.example.ui.components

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
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.CompassCalibration
import androidx.compose.material.icons.outlined.HistoryEdu
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Policy
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Radar
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.GoogleSignInButton
import com.example.domain.Destination
import com.example.domain.SafetyProtocol
import com.example.ui.theme.CategoryAtmosphere
import com.example.ui.theme.LocalNoctisTokens

@Composable
fun EditorialMasthead(
    atmosphere: CategoryAtmosphere,
    isSignedIn: Boolean,
    savedCount: Int,
    onSavedClick: () -> Unit,
    onAccountClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalNoctisTokens.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(tokens.surface)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(tokens.primary),
                )
                Text(
                    text = "${stringResource(R.string.masthead_kicker)} • ${atmosphere.code}",
                    style = MaterialTheme.typography.labelSmall,
                    color = tokens.onSurfaceMuted,
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = stringResource(R.string.masthead_title),
                style = MaterialTheme.typography.headlineMedium,
                color = tokens.onSurface,
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(
                shape = CircleShape,
                color = tokens.surfaceElevated,
                border = BorderStroke(1.dp, tokens.outlineHairline),
            ) {
                IconButton(
                    onClick = onSavedClick,
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .testTag("masthead_saved_button"),
                ) {
                    BadgedBox(
                        badge = {
                            if (savedCount > 0) {
                                Badge(
                                    containerColor = tokens.primary,
                                    contentColor = tokens.onPrimary,
                                ) {
                                    Text(savedCount.toString())
                                }
                            }
                        }
                    ) {
                        Icon(
                            imageVector = if (savedCount > 0) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = "Guardados",
                            tint = if (savedCount > 0) tokens.primary else tokens.onSurfaceMuted,
                        )
                    }
                }
            }

            Surface(
                shape = CircleShape,
                color = tokens.surfaceElevated,
                border = BorderStroke(1.dp, tokens.outlineHairline),
            ) {
                IconButton(
                    onClick = onAccountClick,
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .testTag("account_status_button"),
                ) {
                    Icon(
                        imageVector = if (isSignedIn) Icons.Outlined.VerifiedUser else Icons.Outlined.AccountCircle,
                        contentDescription = if (isSignedIn) "Cuenta verificada" else "Iniciar sesión",
                        tint = if (isSignedIn) tokens.primary else tokens.onSurfaceMuted,
                    )
                }
            }
        }
    }
}

@Composable
fun PillSearchBar(
    query: String,
    activeFilterCount: Int,
    onQueryChange: (String) -> Unit,
    onOpenFilters: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalNoctisTokens.current
    Surface(
        shape = CircleShape,
        color = tokens.surfaceElevated,
        border = BorderStroke(1.dp, tokens.outlineHairline),
        tonalElevation = 2.dp,
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 54.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 18.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Outlined.Search,
                contentDescription = null,
                tint = tokens.primary,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Box(modifier = Modifier.weight(1f)) {
                if (query.isEmpty()) {
                    Text(
                        text = stringResource(R.string.search_placeholder),
                        style = MaterialTheme.typography.bodyMedium,
                        color = tokens.onSurfaceMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = tokens.onSurface),
                    cursorBrush = SolidColor(tokens.primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("explore_search_input"),
                )
            }
            if (query.isNotEmpty()) {
                IconButton(
                    onClick = { onQueryChange("") },
                    modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Clear,
                        contentDescription = "Limpiar búsqueda",
                        tint = tokens.onSurfaceMuted,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            Surface(
                shape = CircleShape,
                color = if (activeFilterCount > 0) tokens.primary else tokens.surfaceVariant,
                modifier = Modifier
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onOpenFilters)
                    .testTag("open_filters_button"),
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(12.dp)) {
                    BadgedBox(
                        badge = {
                            if (activeFilterCount > 0) {
                                Badge(
                                    containerColor = tokens.surfaceElevated,
                                    contentColor = tokens.primary,
                                ) {
                                    Text(activeFilterCount.toString())
                                }
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Tune,
                            contentDescription = "Abrir filtros",
                            tint = if (activeFilterCount > 0) tokens.onPrimary else tokens.onSurface,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CategoryAtmosphereBar(
    selectedAtmosphere: CategoryAtmosphere,
    onSelectAtmosphere: (CategoryAtmosphere) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalNoctisTokens.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        CategoryAtmosphere.entries.forEach { category ->
            val selected = category == selectedAtmosphere
            Surface(
                shape = CircleShape,
                color = if (selected) tokens.primary else tokens.surfaceElevated,
                border = BorderStroke(
                    width = 1.dp,
                    color = if (selected) tokens.primary else tokens.outlineHairline,
                ),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .clip(CircleShape)
                    .clickable(
                        role = Role.Tab,
                        onClick = { onSelectAtmosphere(category) },
                    )
                    .testTag("category_tab_${category.name.lowercase()}"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = categoryIcon(category),
                        contentDescription = null,
                        tint = if (selected) tokens.onPrimary else tokens.primary,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = category.filterLabel,
                        style = MaterialTheme.typography.labelLarge,
                        letterSpacing = 0.2.sp,
                        color = if (selected) tokens.onPrimary else tokens.onSurface,
                    )
                }
            }
        }
    }
}

@Composable
fun FeaturedDestinationCarouselCard(
    destination: Destination,
    isSaved: Boolean,
    onToggleSave: (Destination) -> Unit,
    onInspect: (Destination) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalNoctisTokens.current
    Surface(
        shape = MaterialTheme.shapes.large,
        color = tokens.surfaceElevated,
        border = BorderStroke(1.dp, tokens.outlineHairline),
        tonalElevation = 3.dp,
        modifier = modifier
            .width(288.dp)
            .height(324.dp)
            .clip(MaterialTheme.shapes.large)
            .clickable { onInspect(destination) }
            .testTag("featured_card_${destination.id}"),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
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
                                Color.Black.copy(alpha = 0.25f),
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.88f),
                            )
                        )
                    ),
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.56f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                ) {
                    Text(
                        text = "${destination.classificationCode} • NIVEL 0${destination.accessProtocolLevel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.56f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                ) {
                    IconButton(
                        onClick = { onToggleSave(destination) },
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .testTag("save_featured_${destination.id}"),
                    ) {
                        Icon(
                            imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = if (isSaved) "Quitar de guardados" else "Guardar enclave",
                            tint = if (isSaved) tokens.accent else Color.White,
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = destination.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.LocationOn,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.82f),
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = "${destination.region}, ${destination.country}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.86f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "$${destination.startingPackageUsd}",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.per_package_suffix),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.78f),
                        )
                    }

                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.18f),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = null,
                                tint = Color(0xFFFFC107),
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = "${destination.rating}",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CompactDestinationRowCard(
    destination: Destination,
    isSaved: Boolean,
    onToggleSave: (Destination) -> Unit,
    onInspect: (Destination) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalNoctisTokens.current
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = tokens.surfaceElevated,
        border = BorderStroke(1.dp, tokens.outlineHairline),
        tonalElevation = 1.dp,
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable { onInspect(destination) }
            .testTag("destination_card_${destination.id}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                painter = painterResource(id = destination.documentaryImageRes),
                contentDescription = destination.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(width = 96.dp, height = 104.dp)
                    .clip(MaterialTheme.shapes.small),
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${destination.classificationCode} • ${destination.atmosphere.filterLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = tokens.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(
                        onClick = { onToggleSave(destination) },
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .testTag("save_compact_${destination.id}"),
                    ) {
                        Icon(
                            imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = if (isSaved) "Quitar de guardados" else "Guardar enclave",
                            tint = if (isSaved) tokens.primary else tokens.onSurfaceMuted,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }

                Text(
                    text = destination.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = tokens.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.LocationOn,
                        contentDescription = null,
                        tint = tokens.onSurfaceMuted,
                        modifier = Modifier.size(13.dp),
                    )
                    Text(
                        text = "${destination.region}, ${destination.country}",
                        style = MaterialTheme.typography.bodySmall,
                        color = tokens.onSurfaceMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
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
                            text = "${destination.rating} (${destination.reviewCount})",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = tokens.onSurface,
                        )
                    }

                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "$${destination.startingPackageUsd}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = tokens.primary,
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = stringResource(R.string.per_package_suffix),
                            style = MaterialTheme.typography.labelSmall,
                            color = tokens.onSurfaceMuted,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SafetyProtocolNotice(
    protocol: SafetyProtocol,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalNoctisTokens.current
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = tokens.surfaceVariant.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, tokens.statusWarning.copy(alpha = 0.4f)),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Policy,
                        contentDescription = null,
                        tint = tokens.statusWarning,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = stringResource(R.string.safety_notice_title).uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        color = tokens.statusWarning,
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = tokens.statusWarning.copy(alpha = 0.14f),
                ) {
                    Text(
                        text = protocol.code,
                        style = MaterialTheme.typography.labelSmall,
                        color = tokens.statusWarning,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }

            Text(
                text = protocol.requirement,
                style = MaterialTheme.typography.bodySmall,
                color = tokens.onSurface,
            )
            Text(
                text = protocol.ethicalNote,
                style = MaterialTheme.typography.bodySmall,
                color = tokens.onSurfaceMuted,
            )
        }
    }
}

@Composable
fun EditorialAuthCard(
    onAuthSuccess: () -> Unit,
    authError: String?,
    onAuthError: (String) -> Unit,
    modifier: Modifier = Modifier,
    compactTitle: String? = null,
) {
    val tokens = LocalNoctisTokens.current
    Surface(
        shape = MaterialTheme.shapes.large,
        color = tokens.surfaceElevated,
        border = BorderStroke(1.dp, tokens.outlineHairline),
        tonalElevation = 2.dp,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    shape = CircleShape,
                    color = tokens.primary.copy(alpha = 0.14f),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CompassCalibration,
                        contentDescription = null,
                        tint = tokens.primary,
                        modifier = Modifier.padding(10.dp).size(22.dp),
                    )
                }
                Text(
                    text = compactTitle ?: stringResource(R.string.auth_gate_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = tokens.onSurface,
                )
            }

            Text(
                text = stringResource(R.string.auth_gate_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = tokens.onSurfaceMuted,
            )

            if (!authError.isNullOrBlank()) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = tokens.statusWarning.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, tokens.statusWarning.copy(alpha = 0.4f)),
                ) {
                    Text(
                        text = authError,
                        style = MaterialTheme.typography.bodySmall,
                        color = tokens.statusWarning,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }

            GoogleSignInButton(
                onAuthSuccess = onAuthSuccess,
                onAuthError = onAuthError,
            )
        }
    }
}

private fun categoryIcon(category: CategoryAtmosphere): ImageVector = when (category) {
    CategoryAtmosphere.BASE -> Icons.Outlined.Public
    CategoryAtmosphere.UAP_EXTRATERRESTRIAL -> Icons.Outlined.Radar
    CategoryAtmosphere.SUPERNATURAL_MYSTERY -> Icons.Outlined.Visibility
    CategoryAtmosphere.TRAGIC_SOMBER -> Icons.Outlined.HistoryEdu
}
