package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.Hotel
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.Route
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.signOut
import com.example.domain.ArchiveCatalog
import com.example.domain.BookingRecord
import com.example.domain.BookingStatus
import com.example.ui.components.DigitalItineraryPassDialog
import com.example.ui.components.EditorialAuthCard
import com.example.ui.components.EditorialMasthead
import com.example.ui.theme.CategoryAtmosphere
import com.example.ui.theme.LocalNoctisTokens
import com.example.ui.viewmodel.BookingMutationState
import com.example.ui.viewmodel.BookingViewModel
import com.example.ui.viewmodel.UiState
import com.google.firebase.auth.FirebaseUser

@Composable
fun ItineraryAuthGateScreen(
    atmosphere: CategoryAtmosphere,
    savedCount: Int,
    onSavedClick: () -> Unit,
    onAuthSuccess: () -> Unit,
    onAccountClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalNoctisTokens.current
    var authError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(tokens.surface),
    ) {
        EditorialMasthead(
            atmosphere = atmosphere,
            isSignedIn = false,
            savedCount = savedCount,
            onSavedClick = onSavedClick,
            onAccountClick = onAccountClick,
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            contentAlignment = Alignment.Center,
        ) {
            EditorialAuthCard(
                onAuthSuccess = {
                    authError = null
                    onAuthSuccess()
                },
                authError = authError,
                onAuthError = { authError = it },
                modifier = Modifier.widthIn(max = 520.dp),
            )
        }
    }
}

@Composable
fun ItineraryScreen(
    user: FirebaseUser,
    atmosphere: CategoryAtmosphere,
    savedCount: Int,
    bookingsState: UiState<List<BookingRecord>>,
    mutationState: BookingMutationState,
    bookingViewModel: BookingViewModel,
    onExploreClick: () -> Unit,
    onSavedClick: () -> Unit,
    onAccountClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalNoctisTokens.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var pendingCancelBooking by remember { mutableStateOf<BookingRecord?>(null) }
    var editingBooking by remember { mutableStateOf<BookingRecord?>(null) }
    var viewingPassBooking by remember { mutableStateOf<BookingRecord?>(null) }
    var selectedStatusFilter by remember { mutableStateOf(BookingStatus.CONFIRMED) }

    viewingPassBooking?.let { booking ->
        DigitalItineraryPassDialog(
            booking = booking,
            onDismiss = { viewingPassBooking = null },
            primaryCtaLabel = "Cerrar Pase",
            onPrimaryCta = { viewingPassBooking = null },
        )
    }

    pendingCancelBooking?.let { booking ->
        AlertDialog(
            onDismissRequest = { pendingCancelBooking = null },
            containerColor = tokens.surfaceElevated,
            title = {
                Text(
                    text = stringResource(R.string.confirm_cancel_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = tokens.onSurface,
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.confirm_cancel_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = tokens.onSurfaceMuted,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        bookingViewModel.cancelBooking(booking.id)
                        pendingCancelBooking = null
                    },
                    modifier = Modifier.testTag("confirm_cancel_dialog_button"),
                ) {
                    Text(stringResource(R.string.confirm_action), color = tokens.statusWarning)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingCancelBooking = null }) {
                    Text(stringResource(R.string.dismiss_action), color = tokens.onSurfaceMuted)
                }
            },
        )
    }

    editingBooking?.let { booking ->
        EditBookingDialog(
            booking = booking,
            onDismiss = { editingBooking = null },
            onSave = { guests, nights, notes ->
                val dest = ArchiveCatalog.findById(booking.destinationId)
                val unitExp = dest?.expeditions?.firstOrNull { it.id == booking.expeditionId }?.priceUsd
                    ?: (booking.totalUsd.toInt() / booking.guestsCount.toInt().coerceAtLeast(1))
                val unitHotel = dest?.nearbyHotels?.firstOrNull { it.id == booking.hotelId }?.nightlyRateUsd ?: 190
                bookingViewModel.updateBookingDetails(
                    booking = booking,
                    guestsCount = guests,
                    nightsCount = nights,
                    departureDateIso = booking.departureDateIso,
                    specialNotes = notes,
                    unitExpeditionUsd = unitExp,
                    unitHotelUsd = unitHotel,
                )
                editingBooking = null
            },
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(tokens.surface),
    ) {
        EditorialMasthead(
            atmosphere = atmosphere,
            isSignedIn = true,
            savedCount = savedCount,
            onSavedClick = onSavedClick,
            onAccountClick = onAccountClick,
        )

        Surface(
            color = tokens.surfaceElevated,
            border = BorderStroke(1.dp, tokens.outlineHairline),
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 4.dp),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(
                        text = "CUENTA SINCRONIZADA",
                        style = MaterialTheme.typography.labelSmall,
                        color = tokens.primary,
                    )
                    Text(
                        text = user.email ?: user.displayName ?: user.uid,
                        style = MaterialTheme.typography.bodySmall,
                        color = tokens.onSurface,
                    )
                }
                OutlinedButton(
                    onClick = { signOut(credentialManager, scope) },
                    shape = CircleShape,
                    border = BorderStroke(1.dp, tokens.outlineHairline),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("sign_out_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.Logout,
                        contentDescription = null,
                        tint = tokens.onSurfaceMuted,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.padding(start = 6.dp))
                    Text(
                        text = stringResource(R.string.sign_out_cta),
                        style = MaterialTheme.typography.labelMedium,
                        color = tokens.onSurface,
                    )
                }
            }
        }

        // Segmented Status Tabs (Activas | Anuladas)
        Surface(
            shape = CircleShape,
            color = tokens.surfaceVariant,
            border = BorderStroke(1.dp, tokens.outlineHairline),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
        ) {
            Row(modifier = Modifier.padding(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                BookingStatus.entries.forEach { status ->
                    val selected = selectedStatusFilter == status
                    val label = if (status == BookingStatus.CONFIRMED) {
                        stringResource(R.string.tab_active_bookings)
                    } else {
                        stringResource(R.string.tab_cancelled_bookings)
                    }
                    Surface(
                        shape = CircleShape,
                        color = if (selected) tokens.primary else tokens.surfaceVariant,
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(CircleShape)
                            .clickable { selectedStatusFilter = status }
                            .testTag("booking_tab_${status.name.lowercase()}"),
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 12.dp)) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) tokens.onPrimary else tokens.onSurfaceMuted,
                            )
                        }
                    }
                }
            }
        }

        if (mutationState is BookingMutationState.Error) {
            Surface(
                color = tokens.statusWarning.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, tokens.statusWarning.copy(alpha = 0.45f)),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp),
            ) {
                Text(
                    text = mutationState.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = tokens.statusWarning,
                    modifier = Modifier.padding(12.dp),
                )
            }
        }

        when (bookingsState) {
            is UiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = tokens.primary)
                }
            }

            is UiState.Error -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(20.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = tokens.surfaceElevated,
                        border = BorderStroke(1.dp, tokens.statusWarning.copy(alpha = 0.5f)),
                        modifier = Modifier.widthIn(max = 520.dp),
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = "Error de sincronización",
                                style = MaterialTheme.typography.titleLarge,
                                color = tokens.onSurface,
                            )
                            Text(
                                text = bookingsState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = tokens.onSurfaceMuted,
                            )
                        }
                    }
                }
            }

            is UiState.Success -> {
                val filteredBookings = bookingsState.data.filter { it.resolvedStatus() == selectedStatusFilter }
                if (filteredBookings.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize().padding(20.dp),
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
                                        imageVector = Icons.Outlined.ConfirmationNumber,
                                        contentDescription = null,
                                        tint = tokens.primary,
                                        modifier = Modifier.padding(12.dp).size(26.dp),
                                    )
                                }
                                Text(
                                    text = if (selectedStatusFilter == BookingStatus.CONFIRMED) {
                                        stringResource(R.string.itinerary_empty_title)
                                    } else {
                                        "Sin reservas anuladas"
                                    },
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = tokens.onSurface,
                                )
                                Text(
                                    text = stringResource(R.string.itinerary_empty_body),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = tokens.onSurfaceMuted,
                                )
                                if (selectedStatusFilter == BookingStatus.CONFIRMED) {
                                    Button(
                                        onClick = onExploreClick,
                                        shape = CircleShape,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = tokens.primary,
                                            contentColor = tokens.onPrimary,
                                        ),
                                        modifier = Modifier
                                            .defaultMinSize(minHeight = 48.dp)
                                            .testTag("empty_itinerary_explore_button"),
                                    ) {
                                        Text(
                                            text = stringResource(R.string.itinerary_explore_cta),
                                            style = MaterialTheme.typography.labelLarge,
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 760.dp)
                            .align(Alignment.CenterHorizontally),
                    ) {
                        items(filteredBookings, key = { it.id }) { booking ->
                            BookingRecordCard(
                                booking = booking,
                                onViewPass = { viewingPassBooking = booking },
                                onEdit = { editingBooking = booking },
                                onRequestCancel = { pendingCancelBooking = booking },
                                onDelete = { bookingViewModel.deleteBooking(booking.id) },
                            )
                        }
                        item { Spacer(modifier = Modifier.height(12.dp)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun BookingRecordCard(
    booking: BookingRecord,
    onViewPass: () -> Unit,
    onEdit: () -> Unit,
    onRequestCancel: () -> Unit,
    onDelete: () -> Unit,
) {
    val tokens = LocalNoctisTokens.current
    val status = booking.resolvedStatus()
    val isConfirmed = status == BookingStatus.CONFIRMED
    val destination = remember(booking.destinationId) { ArchiveCatalog.findById(booking.destinationId) }

    Surface(
        shape = MaterialTheme.shapes.large,
        color = tokens.surfaceElevated,
        border = BorderStroke(
            width = 1.dp,
            color = if (isConfirmed) tokens.outlineHairline else tokens.statusWarning.copy(alpha = 0.35f),
        ),
        tonalElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("booking_card_${booking.id}"),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (destination != null) {
                    Image(
                        painter = painterResource(id = destination.documentaryImageRes),
                        contentDescription = booking.destinationTitle,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(64.dp)
                            .clip(MaterialTheme.shapes.small),
                    )
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = booking.classificationCode,
                            style = MaterialTheme.typography.labelSmall,
                            color = tokens.primary,
                        )
                        Surface(
                            shape = CircleShape,
                            color = (if (isConfirmed) tokens.primary else tokens.statusWarning).copy(alpha = 0.14f),
                        ) {
                            Text(
                                text = status.labelEs,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isConfirmed) tokens.primary else tokens.statusWarning,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }

                    Text(
                        text = booking.destinationTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = tokens.onSurface,
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Route,
                        contentDescription = null,
                        tint = tokens.primary,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = booking.expeditionName,
                        style = MaterialTheme.typography.bodyMedium,
                        color = tokens.onSurface,
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Hotel,
                        contentDescription = null,
                        tint = tokens.primary,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "${booking.hotelName} (${booking.nightsCount} noches)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = tokens.onSurface,
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CalendarToday,
                        contentDescription = null,
                        tint = tokens.onSurfaceMuted,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "Salida: ${booking.departureDateIso} • ${booking.guestsCount} viajero(s)",
                        style = MaterialTheme.typography.bodySmall,
                        color = tokens.onSurfaceMuted,
                    )
                }
            }

            if (!booking.specialNotes.isNullOrBlank()) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = tokens.surfaceVariant.copy(alpha = 0.6f),
                ) {
                    Text(
                        text = "Observaciones: ${booking.specialNotes}",
                        style = MaterialTheme.typography.bodySmall,
                        color = tokens.onSurfaceMuted,
                        modifier = Modifier.fillMaxWidth().padding(10.dp),
                    )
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
                        text = "IMPORTE VERIFICADO",
                        style = MaterialTheme.typography.labelSmall,
                        color = tokens.onSurfaceMuted,
                    )
                    Text(
                        text = "$${booking.totalUsd} USD",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = tokens.onSurface,
                    )
                }

                if (isConfirmed) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(
                            onClick = onViewPass,
                            shape = CircleShape,
                            border = BorderStroke(1.dp, tokens.primary.copy(alpha = 0.5f)),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("pass_booking_${booking.id}"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.QrCode2,
                                contentDescription = null,
                                tint = tokens.primary,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.padding(start = 4.dp))
                            Text(
                                text = stringResource(R.string.view_pass_cta),
                                style = MaterialTheme.typography.labelMedium,
                                color = tokens.primary,
                            )
                        }
                        OutlinedButton(
                            onClick = onEdit,
                            shape = CircleShape,
                            border = BorderStroke(1.dp, tokens.outlineHairline),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("edit_booking_${booking.id}"),
                        ) {
                            Text(
                                text = stringResource(R.string.edit_notes_cta),
                                style = MaterialTheme.typography.labelMedium,
                                color = tokens.onSurface,
                            )
                        }
                        OutlinedButton(
                            onClick = onRequestCancel,
                            shape = CircleShape,
                            border = BorderStroke(1.dp, tokens.statusWarning.copy(alpha = 0.5f)),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("cancel_booking_${booking.id}"),
                        ) {
                            Text(
                                text = stringResource(R.string.cancel_booking_cta),
                                style = MaterialTheme.typography.labelMedium,
                                color = tokens.statusWarning,
                            )
                        }
                    }
                } else {
                    OutlinedButton(
                        onClick = onDelete,
                        shape = CircleShape,
                        border = BorderStroke(1.dp, tokens.outlineHairline),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("delete_booking_${booking.id}"),
                    ) {
                        Text(
                            text = stringResource(R.string.delete_record_cta),
                            style = MaterialTheme.typography.labelMedium,
                            color = tokens.onSurfaceMuted,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EditBookingDialog(
    booking: BookingRecord,
    onDismiss: () -> Unit,
    onSave: (guests: Int, nights: Int, notes: String?) -> Unit,
) {
    val tokens = LocalNoctisTokens.current
    var guests by remember { mutableIntStateOf(booking.guestsCount.toInt().coerceIn(1, 8)) }
    var nights by remember { mutableIntStateOf(booking.nightsCount.toInt().coerceIn(1, 14)) }
    var notes by remember { mutableStateOf(booking.specialNotes.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = tokens.surfaceElevated,
        title = {
            Text(
                text = "Ajustar Itinerario",
                style = MaterialTheme.typography.titleLarge,
                color = tokens.onSurface,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Viajeros: $guests", style = MaterialTheme.typography.bodyMedium, color = tokens.onSurface)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(
                            onClick = { if (guests > 1) guests-- },
                            modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                        ) { Text("-") }
                        OutlinedButton(
                            onClick = { if (guests < 8) guests++ },
                            modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                        ) { Text("+") }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Noches: $nights", style = MaterialTheme.typography.bodyMedium, color = tokens.onSurface)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(
                            onClick = { if (nights > 1) nights-- },
                            modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                        ) { Text("-") }
                        OutlinedButton(
                            onClick = { if (nights < 14) nights++ },
                            modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                        ) { Text("+") }
                    }
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { if (it.length <= 300) notes = it },
                    label = { Text(stringResource(R.string.booking_notes_label)) },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(guests, nights, notes) }) {
                Text("Guardar", color = tokens.primary)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.dismiss_action), color = tokens.onSurfaceMuted)
            }
        },
    )
}
