package com.example.data

import android.content.Context
import com.example.R
import com.example.domain.BookingRecord
import com.example.domain.BookingStatus
import com.example.domain.Destination
import com.example.domain.HotelStay
import com.example.domain.RouteExpedition
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class BookingRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("El usuario debe iniciar sesión con Google antes de acceder a Firestore.")
    }

    fun observeBookings(userId: String): Flow<List<BookingRecord>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "La sesión activa no coincide con el usuario solicitado." }
        val path = "users/$uid/bookings"
        emitAll(
            db.collection("users")
                .document(uid)
                .collection("bookings")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        BookingRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun createBooking(
        destination: Destination,
        expedition: RouteExpedition,
        hotel: HotelStay,
        departureDateIso: String,
        guestsCount: Int,
        nightsCount: Int,
        specialNotes: String?,
    ): Result<String> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/bookings"
        return try {
            val uid = requireUserId()
            require(guestsCount in 1..8) { "El número de viajeros debe estar entre 1 y 8." }
            require(nightsCount in 1..14) { "La estancia debe ser entre 1 y 14 noches." }
            require(departureDateIso.length in 8..32) { "Fecha de expedición inválida." }

            val sanitizedNotes = specialNotes?.trim()?.takeIf { it.isNotEmpty() }
            if (sanitizedNotes != null) {
                require(sanitizedNotes.length <= 300) { "Las observaciones no pueden exceder 300 caracteres." }
            }

            val totalUsd = (expedition.priceUsd * guestsCount) + (hotel.nightlyRateUsd * nightsCount)
            val docRef = db.collection("users").document(uid).collection("bookings").document()
            docPath = docRef.path

            val rawPayload: Map<String, Any?> = mapOf(
                "userId" to uid,
                "destinationId" to destination.id,
                "destinationTitle" to destination.title,
                "destinationCategory" to destination.atmosphere.name,
                "classificationCode" to destination.classificationCode,
                "expeditionId" to expedition.id,
                "expeditionName" to expedition.name,
                "hotelId" to hotel.id,
                "hotelName" to hotel.name,
                "departureDateIso" to departureDateIso,
                "guestsCount" to guestsCount.toLong(),
                "nightsCount" to nightsCount.toLong(),
                "totalUsd" to totalUsd.toLong(),
                "status" to BookingStatus.CONFIRMED.name,
                "specialNotes" to sanitizedNotes,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            @Suppress("UNCHECKED_CAST")
            val cleanPayload = rawPayload.filterValues { it != null } as Map<String, Any>
            docRef.set(cleanPayload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateBookingDetails(
        userId: String,
        bookingId: String,
        guestsCount: Int,
        nightsCount: Int,
        totalUsd: Long,
        departureDateIso: String,
        specialNotes: String?,
    ): Result<Unit> {
        var docPath = "users/$userId/bookings/$bookingId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "La sesión activa no coincide con el propietario." }
            require(bookingId.isNotBlank()) { "El identificador de reserva es obligatorio." }
            require(guestsCount in 1..8) { "El número de viajeros debe estar entre 1 y 8." }
            require(nightsCount in 1..14) { "La estancia debe ser entre 1 y 14 noches." }
            require(departureDateIso.length in 8..32) { "Fecha inválida." }

            val sanitizedNotes = specialNotes?.trim().orEmpty()
            require(sanitizedNotes.length <= 300) { "Las observaciones no pueden exceder 300 caracteres." }

            val docRef = db.collection("users").document(uid).collection("bookings").document(bookingId)
            docPath = docRef.path
            val updates = mapOf(
                "guestsCount" to guestsCount.toLong(),
                "nightsCount" to nightsCount.toLong(),
                "totalUsd" to totalUsd,
                "departureDateIso" to departureDateIso,
                "specialNotes" to sanitizedNotes,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            docRef.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun cancelBooking(userId: String, bookingId: String): Result<Unit> {
        var docPath = "users/$userId/bookings/$bookingId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "La sesión activa no coincide con el propietario." }
            require(bookingId.isNotBlank()) { "El identificador de reserva es obligatorio." }

            val docRef = db.collection("users").document(uid).collection("bookings").document(bookingId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "status" to BookingStatus.CANCELLED.name,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteBooking(userId: String, bookingId: String): Result<Unit> {
        var docPath = "users/$userId/bookings/$bookingId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "La sesión activa no coincide con el propietario." }
            require(bookingId.isNotBlank()) { "El identificador de reserva es obligatorio." }

            val docRef = db.collection("users").document(uid).collection("bookings").document(bookingId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}
