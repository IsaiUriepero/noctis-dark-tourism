package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BookingRepository
import com.example.domain.BookingRecord
import com.example.domain.Destination
import com.example.domain.HotelStay
import com.example.domain.RouteExpedition
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

sealed interface BookingMutationState {
    data object Idle : BookingMutationState
    data object Submitting : BookingMutationState
    data class Success(val message: String) : BookingMutationState
    data class Error(val message: String) : BookingMutationState
}

class BookingViewModel(
    private val repository: BookingRepository,
    private val currentUserId: String,
) : ViewModel() {

    val bookingsState: StateFlow<UiState<List<BookingRecord>>> = repository
        .observeBookings(currentUserId)
        .map<List<BookingRecord>, UiState<List<BookingRecord>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing bookings", rootError)
            emit(UiState.Error(rootError.localizedMessage ?: "No se pudieron sincronizar tus reservas."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading,
        )

    private val _mutationState = MutableStateFlow<BookingMutationState>(BookingMutationState.Idle)
    val mutationState: StateFlow<BookingMutationState> = _mutationState.asStateFlow()

    fun createBooking(
        destination: Destination,
        expedition: RouteExpedition,
        hotel: HotelStay,
        departureDateIso: String,
        guestsCount: Int,
        nightsCount: Int,
        specialNotes: String?,
        onConfirmed: (BookingRecord) -> Unit,
    ) {
        viewModelScope.launch {
            _mutationState.value = BookingMutationState.Submitting
            val result = repository.createBooking(
                destination = destination,
                expedition = expedition,
                hotel = hotel,
                departureDateIso = departureDateIso,
                guestsCount = guestsCount,
                nightsCount = nightsCount,
                specialNotes = specialNotes,
            )
            result.fold(
                onSuccess = { bookingId ->
                    val created = BookingRecord(
                        id = bookingId,
                        userId = currentUserId,
                        destinationId = destination.id,
                        destinationTitle = destination.title,
                        destinationCategory = destination.atmosphere.name,
                        classificationCode = destination.classificationCode,
                        expeditionId = expedition.id,
                        expeditionName = expedition.name,
                        hotelId = hotel.id,
                        hotelName = hotel.name,
                        departureDateIso = departureDateIso,
                        guestsCount = guestsCount.toLong(),
                        nightsCount = nightsCount.toLong(),
                        totalUsd = ((expedition.priceUsd * guestsCount) + (hotel.nightlyRateUsd * nightsCount)).toLong(),
                        specialNotes = specialNotes?.trim()?.takeIf { it.isNotEmpty() },
                    )
                    _mutationState.value = BookingMutationState.Success("Itinerario confirmado y archivado.")
                    onConfirmed(created)
                },
                onFailure = { error ->
                    _mutationState.value = BookingMutationState.Error(
                        error.localizedMessage ?: "No se pudo confirmar la reserva."
                    )
                },
            )
        }
    }

    fun updateBookingDetails(
        booking: BookingRecord,
        guestsCount: Int,
        nightsCount: Int,
        departureDateIso: String,
        specialNotes: String?,
        unitExpeditionUsd: Int,
        unitHotelUsd: Int,
    ) {
        viewModelScope.launch {
            _mutationState.value = BookingMutationState.Submitting
            val recalculatedTotal = ((unitExpeditionUsd * guestsCount) + (unitHotelUsd * nightsCount)).toLong()
            val result = repository.updateBookingDetails(
                userId = currentUserId,
                bookingId = booking.id,
                guestsCount = guestsCount,
                nightsCount = nightsCount,
                totalUsd = recalculatedTotal,
                departureDateIso = departureDateIso,
                specialNotes = specialNotes,
            )
            result.fold(
                onSuccess = {
                    _mutationState.value = BookingMutationState.Success("Reserva actualizada.")
                },
                onFailure = { error ->
                    _mutationState.value = BookingMutationState.Error(
                        error.localizedMessage ?: "No se pudo actualizar la reserva."
                    )
                },
            )
        }
    }

    fun cancelBooking(bookingId: String) {
        viewModelScope.launch {
            _mutationState.value = BookingMutationState.Submitting
            repository.cancelBooking(currentUserId, bookingId).fold(
                onSuccess = {
                    _mutationState.value = BookingMutationState.Success("Reserva anulada.")
                },
                onFailure = { error ->
                    _mutationState.value = BookingMutationState.Error(
                        error.localizedMessage ?: "Error al anular la reserva."
                    )
                },
            )
        }
    }

    fun deleteBooking(bookingId: String) {
        viewModelScope.launch {
            _mutationState.value = BookingMutationState.Submitting
            repository.deleteBooking(currentUserId, bookingId).fold(
                onSuccess = {
                    _mutationState.value = BookingMutationState.Success("Registro eliminado.")
                },
                onFailure = { error ->
                    _mutationState.value = BookingMutationState.Error(
                        error.localizedMessage ?: "Error al eliminar el registro."
                    )
                },
            )
        }
    }

    fun clearMutationState() {
        _mutationState.value = BookingMutationState.Idle
    }

    private companion object {
        const val TAG = "BookingVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
