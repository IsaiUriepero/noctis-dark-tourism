package com.example.domain

import androidx.annotation.DrawableRes
import androidx.annotation.Keep
import com.example.ui.theme.CategoryAtmosphere
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

data class SafetyProtocol(
    val code: String,
    val requirement: String,
    val ethicalNote: String,
)

data class RouteExpedition(
    val id: String,
    val destinationId: String,
    val name: String,
    val durationHours: Int,
    val guideCredential: String,
    val maxGroupSize: Int,
    val protocolScope: String,
    val priceUsd: Int,
)

data class HotelStay(
    val id: String,
    val destinationId: String,
    val name: String,
    val categoryLabel: String,
    val distanceKm: Double,
    val transferIncluded: Boolean,
    val nightlyRateUsd: Int,
    val rating: Double,
    val amenities: List<String>,
)

data class Destination(
    val id: String,
    val slug: String,
    val title: String,
    val region: String,
    val country: String,
    val atmosphere: CategoryAtmosphere,
    val classificationCode: String,
    val coordinates: String,
    val accessProtocolLevel: Int,
    val rating: Double,
    val reviewCount: Int,
    val highlights: List<String>,
    @DrawableRes val documentaryImageRes: Int,
    val editorialSummary: String,
    val fieldDossier: String,
    val safetyProtocol: SafetyProtocol,
    val expeditions: List<RouteExpedition>,
    val nearbyHotels: List<HotelStay>,
) {
    val startingPackageUsd: Int
        get() {
            val minExp = expeditions.minOfOrNull { it.priceUsd } ?: 0
            val minHotel = nearbyHotels.minOfOrNull { it.nightlyRateUsd } ?: 0
            return minExp + minHotel
        }
}

enum class BookingStatus(val labelEs: String) {
    CONFIRMED("Confirmada"),
    CANCELLED("Anulada");

    companion object {
        fun fromRaw(raw: String?): BookingStatus =
            entries.firstOrNull { it.name == raw } ?: CONFIRMED
    }
}

@Keep
@IgnoreExtraProperties
data class BookingRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val destinationId: String = "",
    val destinationTitle: String = "",
    val destinationCategory: String = CategoryAtmosphere.BASE.name,
    val classificationCode: String = "",
    val expeditionId: String = "",
    val expeditionName: String = "",
    val hotelId: String = "",
    val hotelName: String = "",
    val departureDateIso: String = "",
    val guestsCount: Long = 1L,
    val nightsCount: Long = 2L,
    val totalUsd: Long = 0L,
    val status: String = BookingStatus.CONFIRMED.name,
    val specialNotes: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun resolvedAtmosphere(): CategoryAtmosphere =
        CategoryAtmosphere.entries.firstOrNull { it.name == destinationCategory } ?: CategoryAtmosphere.BASE

    fun resolvedStatus(): BookingStatus = BookingStatus.fromRaw(status)
}
