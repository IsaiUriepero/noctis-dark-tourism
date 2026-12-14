package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.Destination
import com.example.ui.components.EditorialAuthCard
import com.example.ui.theme.CategoryAtmosphere
import com.example.ui.theme.LocalNoctisTokens
import com.example.ui.viewmodel.BookingMutationState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingScreen(
    destination: Destination,
    initialExpeditionId: String?,
    initialHotelId: String?,
    isSignedIn: Boolean,
    mutationState: BookingMutationState,
    onAtmosphereEnter: (CategoryAtmosphere) -> Unit,
    onAtmosphereExit: () -> Unit,
    onBack: () -> Unit,
    onConfirmBooking: (
        expeditionId: String,
        hotelId: String,
        departureDateIso: String,
        guestsCount: Int,
        nightsCount: Int,
        specialNotes: String?,
    ) -> Unit,
    onAuthSuccess: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalNoctisTokens.current

    DisposableEffect(destination.id) {
        onAtmosphereEnter(destination.atmosphere)
        onDispose { onAtmosphereExit() }
    }

    var selectedExpeditionId by rememberSaveable(destination.id, initialExpeditionId) {
        mutableStateOf(
            initialExpeditionId?.takeIf { id -> destination.expeditions.any { it.id == id } }
                ?: destination.expeditions.first().id
        )
    }
    var selectedHotelId by rememberSaveable(destination.id, initialHotelId) {
        mutableStateOf(
            initialHotelId?.takeIf { id -> destination.nearbyHotels.any { it.id == id } }
                ?: destination.nearbyHotels.first().id
        )
    }
    var guestsCount by rememberSaveable { mutableIntStateOf(1) }
    var nightsCount by rememberSaveable { mutableIntStateOf(2) }
    var specialNotes by rememberSaveable { mutableStateOf("") }
    var authError by remember { mutableStateOf<String?>(null) }

    val dayMillis = 24L * 60L * 60L * 1000L
    val defaultMillis = remember { System.currentTimeMillis() + (7L * dayMillis) }
    var selectedDateMillis by rememberSaveable { mutableStateOf(defaultMillis) }
    var showDatePicker by remember { mutableStateOf(false) }

    val selectedExpedition = destination.expeditions.first { it.id == selectedExpeditionId }
    val selectedHotel = destination.nearbyHotels.first { it.id == selectedHotelId }
    val expeditionSubtotal = selectedExpedition.priceUsd * guestsCount
    val hotelSubtotal = selectedHotel.nightlyRateUsd * nightsCount
    val totalUsd = expeditionSubtotal + hotelSubtotal
    val checkInIso = remember(selectedDateMillis) { formatUtcIsoDate(selectedDateMillis) }
    val checkOutIso = remember(selectedDateMillis, nightsCount) {
        formatUtcIsoDate(selectedDateMillis + (nightsCount * dayMillis))
    }
    val isSubmitting = mutationState is BookingMutationState.Submitting

    if (showDatePicker) {
        val todayStartUtc = remember { (System.currentTimeMillis() / dayMillis) * dayMillis }
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = selectedDateMillis,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    return utcTimeMillis >= todayStartUtc
                }
            },
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { selectedDateMillis = it }
                        showDatePicker = false
                    },
                ) {
                    Text(stringResource(R.string.confirm_action), color = tokens.primary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(stringResource(R.string.dismiss_action), color = tokens.onSurfaceMuted)
                }
            },
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Scaffold(
        containerColor = tokens.surface,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Surface(
                color = tokens.surface,
                border = BorderStroke(1.dp, tokens.outlineHairline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .testTag("booking_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = stringResource(R.string.back_cd),
                            tint = tokens.onSurface,
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Text(
                            text = "${destination.classificationCode} • ${destination.title}".uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = tokens.primary,
                        )
                        Text(
                            text = stringResource(R.string.booking_screen_title),
                            style = MaterialTheme.typography.titleLarge,
                            color = tokens.onSurface,
                        )
                    }
                }
            }
        },
        bottomBar = {
            if (isSignedIn) {
                Surface(
                    color = tokens.surfaceElevated,
                    border = BorderStroke(1.dp, tokens.outlineHairline),
                    tonalElevation = 6.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text(
                                    text = stringResource(R.string.booking_total_label),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = tokens.onSurfaceMuted,
                                )
                                Text(
                                    text = "$guestsCount viajero(s) • $nightsCount noche(s)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = tokens.onSurfaceMuted,
                                )
                            }
                            Text(
                                text = "$$totalUsd USD",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = tokens.primary,
                            )
                        }

                        Button(
                            onClick = {
                                onConfirmBooking(
                                    selectedExpeditionId,
                                    selectedHotelId,
                                    checkInIso,
                                    guestsCount,
                                    nightsCount,
                                    specialNotes,
                                )
                            },
                            enabled = !isSubmitting,
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = tokens.primary,
                                contentColor = tokens.onPrimary,
                            ),
                            contentPadding = PaddingValues(vertical = 14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("confirm_booking_button"),
                        ) {
                            if (isSubmitting) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = tokens.onPrimary,
                                    strokeWidth = 2.dp,
                                )
                            } else {
                                Text(
                                    text = stringResource(R.string.booking_confirm_cta),
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            }
                        }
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
            Column(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .align(Alignment.CenterHorizontally)
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                if (mutationState is BookingMutationState.Error) {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = tokens.statusWarning.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, tokens.statusWarning.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = mutationState.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = tokens.statusWarning,
                            modifier = Modifier.padding(14.dp),
                        )
                    }
                }

                // Dual Check-in / Check-out Date Tiles
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = tokens.surfaceElevated,
                        border = BorderStroke(1.dp, tokens.outlineHairline),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 64.dp)
                            .clip(MaterialTheme.shapes.medium)
                            .clickable { showDatePicker = true }
                            .testTag("booking_date_picker_button"),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.booking_checkin_label),
                                style = MaterialTheme.typography.labelSmall,
                                color = tokens.primary,
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.CalendarToday,
                                    contentDescription = null,
                                    tint = tokens.primary,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = checkInIso,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = tokens.onSurface,
                                )
                            }
                        }
                    }

                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = tokens.surfaceElevated,
                        border = BorderStroke(1.dp, tokens.outlineHairline),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 64.dp),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.booking_checkout_label),
                                style = MaterialTheme.typography.labelSmall,
                                color = tokens.onSurfaceMuted,
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.CalendarToday,
                                    contentDescription = null,
                                    tint = tokens.onSurfaceMuted,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = checkOutIso,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = tokens.onSurface,
                                )
                            }
                        }
                    }
                }

                // Travelers & Nights Steppers
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    BookingCounterBox(
                        label = stringResource(R.string.booking_guests_label),
                        value = guestsCount,
                        minValue = 1,
                        maxValue = 8,
                        onValueChange = { guestsCount = it },
                        testTagPrefix = "guests",
                        modifier = Modifier.weight(1f),
                    )
                    BookingCounterBox(
                        label = stringResource(R.string.booking_nights_label),
                        value = nightsCount,
                        minValue = 1,
                        maxValue = 14,
                        onValueChange = { nightsCount = it },
                        testTagPrefix = "nights",
                        modifier = Modifier.weight(1f),
                    )
                }

                // Step 01: Expedition Route
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = stringResource(R.string.booking_step_route),
                        style = MaterialTheme.typography.titleMedium,
                        color = tokens.onSurface,
                    )
                    destination.expeditions.forEach { route ->
                        val active = route.id == selectedExpeditionId
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = if (active) tokens.primary.copy(alpha = 0.08f) else tokens.surfaceElevated,
                            border = BorderStroke(
                                width = if (active) 1.5.dp else 1.dp,
                                color = if (active) tokens.primary else tokens.outlineHairline,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(MaterialTheme.shapes.medium)
                                .clickable { selectedExpeditionId = route.id }
                                .testTag("select_expedition_${route.id}"),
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
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        if (active) {
                                            Icon(
                                                imageVector = Icons.Outlined.CheckCircle,
                                                contentDescription = "Ruta seleccionada",
                                                tint = tokens.primary,
                                                modifier = Modifier.size(16.dp),
                                            )
                                        }
                                        Text(
                                            text = route.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = tokens.onSurface,
                                        )
                                    }
                                    Text(
                                        text = "${route.durationHours}h • Guía: ${route.guideCredential}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = tokens.onSurfaceMuted,
                                    )
                                }
                                Text(
                                    text = "$${route.priceUsd}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (active) tokens.primary else tokens.onSurface,
                                )
                            }
                        }
                    }
                }

                // Step 02: Base Hotel
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = stringResource(R.string.booking_step_hotel),
                        style = MaterialTheme.typography.titleMedium,
                        color = tokens.onSurface,
                    )
                    destination.nearbyHotels.forEach { hotel ->
                        val active = hotel.id == selectedHotelId
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = if (active) tokens.primary.copy(alpha = 0.08f) else tokens.surfaceElevated,
                            border = BorderStroke(
                                width = if (active) 1.5.dp else 1.dp,
                                color = if (active) tokens.primary else tokens.outlineHairline,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(MaterialTheme.shapes.medium)
                                .clickable { selectedHotelId = hotel.id }
                                .testTag("select_hotel_${hotel.id}"),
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
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        if (active) {
                                            Icon(
                                                imageVector = Icons.Outlined.CheckCircle,
                                                contentDescription = "Alojamiento seleccionado",
                                                tint = tokens.primary,
                                                modifier = Modifier.size(16.dp),
                                            )
                                        }
                                        Text(
                                            text = hotel.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = tokens.onSurface,
                                        )
                                    }
                                    Text(
                                        text = "${hotel.distanceKm} km del enclave • Traslado incluido",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = tokens.onSurfaceMuted,
                                    )
                                }
                                Text(
                                    text = "$${hotel.nightlyRateUsd}/n",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (active) tokens.primary else tokens.onSurface,
                                )
                            }
                        }
                    }
                }

                // Price Breakdown Card
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = tokens.surfaceElevated,
                    border = BorderStroke(1.dp, tokens.outlineHairline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.booking_breakdown_title),
                            style = MaterialTheme.typography.titleSmall,
                            color = tokens.onSurface,
                        )
                        PriceBreakdownRow(
                            label = "Expedición ($guestsCount × $${selectedExpedition.priceUsd})",
                            amount = "$$expeditionSubtotal USD",
                        )
                        PriceBreakdownRow(
                            label = "Alojamiento ($nightsCount × $${selectedHotel.nightlyRateUsd})",
                            amount = "$$hotelSubtotal USD",
                        )
                        PriceBreakdownRow(
                            label = "Traslado logístico al enclave",
                            amount = "Incluido",
                        )
                        HorizontalDivider(thickness = 1.dp, color = tokens.outlineHairline)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Total a confirmar",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = tokens.onSurface,
                            )
                            Text(
                                text = "$$totalUsd USD",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = tokens.primary,
                            )
                        }
                    }
                }

                // Optional notes
                OutlinedTextField(
                    value = specialNotes,
                    onValueChange = { if (it.length <= 300) specialNotes = it },
                    label = {
                        Text(
                            text = stringResource(R.string.booking_notes_label),
                            style = MaterialTheme.typography.bodySmall,
                        )
                    },
                    supportingText = {
                        Text(
                            text = "${specialNotes.length}/300",
                            style = MaterialTheme.typography.labelSmall,
                        )
                    },
                    maxLines = 3,
                    shape = MaterialTheme.shapes.medium,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = tokens.primary,
                        unfocusedBorderColor = tokens.outlineHairline,
                        focusedContainerColor = tokens.surfaceElevated,
                        unfocusedContainerColor = tokens.surfaceElevated,
                        focusedTextColor = tokens.onSurface,
                        unfocusedTextColor = tokens.onSurface,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("booking_notes_input"),
                )

                if (!isSignedIn) {
                    EditorialAuthCard(
                        compactTitle = "Autenticación requerida para confirmar",
                        onAuthSuccess = { authError = null; onAuthSuccess() },
                        authError = authError,
                        onAuthError = { authError = it },
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun PriceBreakdownRow(label: String, amount: String) {
    val tokens = LocalNoctisTokens.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = tokens.onSurfaceMuted,
        )
        Text(
            text = amount,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = tokens.onSurface,
        )
    }
}

@Composable
private fun BookingCounterBox(
    label: String,
    value: Int,
    minValue: Int,
    maxValue: Int,
    onValueChange: (Int) -> Unit,
    testTagPrefix: String,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalNoctisTokens.current
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = tokens.surfaceElevated,
        border = BorderStroke(1.dp, tokens.outlineHairline),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = tokens.onSurfaceMuted,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = { if (value > minValue) onValueChange(value - 1) },
                    enabled = value > minValue,
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .testTag("${testTagPrefix}_dec"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Remove,
                        contentDescription = "Disminuir $label",
                        tint = if (value > minValue) tokens.onSurface else tokens.onSurfaceMuted.copy(alpha = 0.4f),
                    )
                }
                Text(
                    text = value.toString().padStart(2, '0'),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = tokens.onSurface,
                )
                IconButton(
                    onClick = { if (value < maxValue) onValueChange(value + 1) },
                    enabled = value < maxValue,
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .testTag("${testTagPrefix}_inc"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Add,
                        contentDescription = "Aumentar $label",
                        tint = if (value < maxValue) tokens.onSurface else tokens.onSurfaceMuted.copy(alpha = 0.4f),
                    )
                }
            }
        }
    }
}

private fun formatUtcIsoDate(utcMillis: Long): String {
    val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    formatter.timeZone = TimeZone.getTimeZone("UTC")
    return formatter.format(Date(utcMillis))
}
