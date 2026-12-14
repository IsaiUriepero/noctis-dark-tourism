package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.domain.BookingRecord
import com.example.domain.BookingStatus
import com.example.ui.theme.CategoryAtmosphere
import com.example.ui.theme.LocalNoctisTokens
import com.example.ui.viewmodel.ArchiveSortOrder
import com.example.ui.viewmodel.ArchiveUiState
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArchiveFilterBottomSheet(
    uiState: ArchiveUiState,
    onDismiss: () -> Unit,
    onReset: () -> Unit,
    onApply: (
        atmosphere: CategoryAtmosphere,
        protocolLevel: Int?,
        maxBudgetUsd: Int,
        sortOrder: ArchiveSortOrder,
    ) -> Unit,
) {
    val tokens = LocalNoctisTokens.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var draftAtmosphere by remember(uiState.activeFilter) { mutableStateOf(uiState.activeFilter) }
    var draftLevel by remember(uiState.protocolLevelFilter) { mutableStateOf(uiState.protocolLevelFilter) }
    var draftBudget by remember(uiState.maxBudgetUsd) { mutableFloatStateOf(uiState.maxBudgetUsd.toFloat()) }
    var draftSort by remember(uiState.sortOrder) { mutableStateOf(uiState.sortOrder) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = tokens.surfaceElevated,
        contentColor = tokens.onSurface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Text(
                text = stringResource(R.string.filters_title),
                style = MaterialTheme.typography.headlineMedium,
                color = tokens.onSurface,
            )

            // Category selection
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "CATEGORÍA Y ATMÓSFERA",
                    style = MaterialTheme.typography.labelSmall,
                    color = tokens.onSurfaceMuted,
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CategoryAtmosphere.entries.forEach { cat ->
                        val selected = cat == draftAtmosphere
                        Surface(
                            shape = CircleShape,
                            color = if (selected) tokens.primary else tokens.surfaceVariant,
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .clip(CircleShape)
                                .clickable { draftAtmosphere = cat },
                        ) {
                            Text(
                                text = cat.filterLabel,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) tokens.onPrimary else tokens.onSurface,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 13.dp),
                            )
                        }
                    }
                }
            }

            // Max Package Budget Slider
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "TARIFA BASE MÁXIMA",
                        style = MaterialTheme.typography.labelSmall,
                        color = tokens.onSurfaceMuted,
                    )
                    Text(
                        text = if (draftBudget >= 1500f) "Sin límite" else "Hasta $${draftBudget.roundToInt()} USD",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = tokens.primary,
                    )
                }
                Slider(
                    value = draftBudget,
                    onValueChange = { draftBudget = it },
                    valueRange = 400f..1500f,
                    steps = 10,
                    colors = SliderDefaults.colors(
                        thumbColor = tokens.primary,
                        activeTrackColor = tokens.primary,
                        inactiveTrackColor = tokens.surfaceVariant,
                    ),
                )
            }

            // Protocol Level
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "NIVEL DE PROTOCOLO DE ACCESO",
                    style = MaterialTheme.typography.labelSmall,
                    color = tokens.onSurfaceMuted,
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf<Int?>(null, 1, 2, 3, 4).forEach { level ->
                        val selected = level == draftLevel
                        Surface(
                            shape = CircleShape,
                            color = if (selected) tokens.primary else tokens.surfaceVariant,
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .clip(CircleShape)
                                .clickable { draftLevel = level },
                        ) {
                            Text(
                                text = if (level == null) "Todos" else "Nivel 0$level",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) tokens.onPrimary else tokens.onSurface,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp),
                            )
                        }
                    }
                }
            }

            // Sort Order
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "ORDENAR POR",
                    style = MaterialTheme.typography.labelSmall,
                    color = tokens.onSurfaceMuted,
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ArchiveSortOrder.entries.forEach { order ->
                        val selected = order == draftSort
                        Surface(
                            shape = CircleShape,
                            color = if (selected) tokens.primary else tokens.surfaceVariant,
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .clip(CircleShape)
                                .clickable { draftSort = order },
                        ) {
                            Text(
                                text = order.labelEs,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) tokens.onPrimary else tokens.onSurface,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp),
                            )
                        }
                    }
                }
            }

            HorizontalDivider(thickness = 1.dp, color = tokens.outlineHairline)

            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        onReset()
                        onDismiss()
                    },
                    shape = CircleShape,
                    border = BorderStroke(1.dp, tokens.outlineHairline),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("reset_filters_button"),
                ) {
                    Text(
                        text = stringResource(R.string.reset_filters_cta),
                        style = MaterialTheme.typography.labelLarge,
                        color = tokens.onSurface,
                    )
                }
                Button(
                    onClick = {
                        onApply(
                            draftAtmosphere,
                            draftLevel,
                            draftBudget.roundToInt(),
                            draftSort,
                        )
                        onDismiss()
                    },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = tokens.primary,
                        contentColor = tokens.onPrimary,
                    ),
                    modifier = Modifier
                        .weight(1.4f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("apply_filters_button"),
                ) {
                    Text(
                        text = stringResource(R.string.apply_filters_cta),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}

@Composable
fun DigitalItineraryPassDialog(
    booking: BookingRecord,
    onDismiss: () -> Unit,
    primaryCtaLabel: String,
    onPrimaryCta: () -> Unit,
) {
    val tokens = LocalNoctisTokens.current
    val isConfirmed = booking.resolvedStatus() == BookingStatus.CONFIRMED
    val referenceCode = remember(booking.id, booking.classificationCode) {
        val tail = booking.id.takeLast(6).uppercase().ifBlank { "ARC904" }
        "${booking.classificationCode}-$tail"
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = MaterialTheme.shapes.large,
            color = tokens.surfaceElevated,
            border = BorderStroke(1.dp, tokens.outlineHairline),
            tonalElevation = 6.dp,
            modifier = Modifier.fillMaxWidth(),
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
                        color = (if (isConfirmed) tokens.primary else tokens.statusWarning).copy(alpha = 0.14f),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            tint = if (isConfirmed) tokens.primary else tokens.statusWarning,
                            modifier = Modifier.padding(10.dp).size(22.dp),
                        )
                    }
                    Column {
                        Text(
                            text = stringResource(R.string.booking_receipt_title),
                            style = MaterialTheme.typography.titleLarge,
                            color = tokens.onSurface,
                        )
                        Text(
                            text = referenceCode,
                            style = MaterialTheme.typography.labelSmall,
                            color = tokens.primary,
                        )
                    }
                }

                Text(
                    text = stringResource(R.string.booking_receipt_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = tokens.onSurfaceMuted,
                )

                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = tokens.surfaceVariant.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, tokens.outlineHairline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        PassRow("Enclave", booking.destinationTitle)
                        PassRow("Expedición", booking.expeditionName)
                        PassRow("Alojamiento", booking.hotelName)
                        PassRow("Salida / Estancia", "${booking.departureDateIso} • ${booking.nightsCount} noche(s)")
                        PassRow("Viajeros", "${booking.guestsCount} persona(s)")
                        HorizontalDivider(thickness = 1.dp, color = tokens.outlineHairline)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "TOTAL VERIFICADO",
                                style = MaterialTheme.typography.labelSmall,
                                color = tokens.onSurfaceMuted,
                            )
                            Text(
                                text = "$${booking.totalUsd} USD",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = tokens.primary,
                            )
                        }
                    }
                }

                // Minimalist architectural barcode pass graphic
                val barColor = tokens.onSurface
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(38.dp),
                ) {
                    val seed = referenceCode.hashCode()
                    val barCount = 36
                    val slotW = size.width / barCount
                    for (i in 0 until barCount) {
                        val weight = (((seed shr (i % 24)) xor (i * 31)) and 0x3) + 1
                        val barW = (slotW * 0.42f) * (weight / 2.2f)
                        drawRect(
                            color = barColor.copy(alpha = 0.78f),
                            topLeft = Offset(i * slotW, 0f),
                            size = Size(barW.coerceAtLeast(2f), size.height),
                        )
                    }
                }

                Button(
                    onClick = onPrimaryCta,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = tokens.primary,
                        contentColor = tokens.onPrimary,
                    ),
                    contentPadding = PaddingValues(vertical = 14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("digital_pass_primary_cta"),
                ) {
                    Text(
                        text = primaryCtaLabel,
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}

@Composable
private fun PassRow(label: String, value: String) {
    val tokens = LocalNoctisTokens.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = tokens.onSurfaceMuted,
            modifier = Modifier.padding(end = 12.dp),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = tokens.onSurface,
        )
    }
}
