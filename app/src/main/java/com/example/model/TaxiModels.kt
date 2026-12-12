package com.example.model

import androidx.annotation.DrawableRes
import androidx.annotation.Keep
import com.example.R
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.roundToLong
import kotlin.math.sin
import kotlin.math.sqrt

enum class TripType(val label: String, val subtitle: String) {
    LOCAL("Local", "City & Hourly / Point-to-Point"),
    OUTSTATION("Outstation", "Intercity across Tamil Nadu")
}

enum class VehicleCategory(
    val displayName: String,
    val sampleModels: String,
    val seats: Int,
    val bags: Int,
    @DrawableRes val imageRes: Int
) {
    HATCHBACK(
        displayName = "Hatchback",
        sampleModels = "Swift, i20, Baleno",
        seats = 4,
        bags = 2,
        imageRes = R.drawable.img_car_hatchback
    ),
    SEDAN(
        displayName = "Sedan",
        sampleModels = "Dzire, Etios, Ciaz",
        seats = 4,
        bags = 3,
        imageRes = R.drawable.img_car_sedan
    ),
    SUV(
        displayName = "SUV",
        sampleModels = "Innova Crysta, Ertiga",
        seats = 7,
        bags = 5,
        imageRes = R.drawable.img_car_suv
    ),
    PREMIUM(
        displayName = "Premium Cars",
        sampleModels = "Camry, E-Class, 5 Series",
        seats = 4,
        bags = 4,
        imageRes = R.drawable.img_car_premium
    );

    companion object {
        fun fromRaw(raw: String?): VehicleCategory =
            entries.firstOrNull { it.name == raw } ?: SEDAN
    }
}

enum class BookingStatus(val label: String) {
    PENDING_CONFIRMATION("Pending Confirmation"),
    CONFIRMED("Confirmed"),
    COMPLETED("Completed"),
    CANCELLED("Cancelled");

    companion object {
        fun fromRaw(raw: String?): BookingStatus =
            entries.firstOrNull { it.name == raw } ?: PENDING_CONFIRMATION
    }
}

enum class ConfirmationChannel(val label: String) {
    NONE("Not Sent"),
    CALL("Call Dispatch"),
    WHATSAPP("WhatsApp");

    companion object {
        fun fromRaw(raw: String?): ConfirmationChannel =
            entries.firstOrNull { it.name == raw } ?: NONE
    }
}

enum class ReferralRewardType(val label: String, val amountInr: Long) {
    APP_VERIFIED("Verified App Referral", 5L),
    CUSTOMER_TO_CUSTOMER("Customer-to-Customer Referral", 10L);

    companion object {
        fun fromRaw(raw: String?): ReferralRewardType? =
            entries.firstOrNull { it.name == raw }
    }
}

enum class ReferralStatus(val label: String) {
    PENDING("Pending Verification"),
    CREDITED("Verified & Credited"),
    CANCELLED("Cancelled");

    companion object {
        fun fromRaw(raw: String?): ReferralStatus =
            entries.firstOrNull { it.name == raw } ?: PENDING
    }
}

@Keep
@IgnoreExtraProperties
data class CustomerProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val mobileNumber: String = "",
    val email: String = "",
    val city: String = "Chennai",
    val referralCode: String = "",
    val referredByCode: String? = null,
    val referredByUid: String? = null,
    val mobileVerified: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ReferralCodeEntry(
    @DocumentId val id: String = "",
    val code: String = "",
    val ownerUid: String = "",
    val ownerFirstName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TariffConfig(
    @DocumentId val id: String = "",
    val userId: String = "",
    val vehicleCategory: String = VehicleCategory.SEDAN.name,
    val localRatePerKm: Long = 0L,
    val localMinFare: Long = 0L,
    val localBaseKm: Long = 0L,
    val outstationRatePerKm: Long = 0L,
    val outstationMinFare: Long = 0L,
    val outstationDriverBatta: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val categoryEnum: VehicleCategory
        get() = VehicleCategory.fromRaw(vehicleCategory)

    val isConfiguredForLocal: Boolean
        get() = localRatePerKm > 0L || localMinFare > 0L

    val isConfiguredForOutstation: Boolean
        get() = outstationRatePerKm > 0L || outstationMinFare > 0L
}

@Keep
@IgnoreExtraProperties
data class TaxiBooking(
    @DocumentId val id: String = "",
    val userId: String = "",
    val bookingRef: String = "",
    val customerName: String = "",
    val customerMobile: String = "",
    val tripType: String = TripType.LOCAL.name,
    val vehicleCategory: String = VehicleCategory.SEDAN.name,
    val pickupAddress: String = "",
    val pickupLat: Double = 0.0,
    val pickupLng: Double = 0.0,
    val dropAddress: String = "",
    val dropLat: Double = 0.0,
    val dropLng: Double = 0.0,
    val distanceKm: Double = 0.0,
    val ratePerKm: Long = 0L,
    val minimumFareApplied: Long = 0L,
    val driverAllowance: Long = 0L,
    val estimatedFare: Long = 0L,
    val pickupDateMillis: Long = 0L,
    val pickupDateLabel: String = "",
    val referralCodeUsed: String? = null,
    val referrerUid: String? = null,
    val referralRewardType: String? = null,
    val referralRewardAmount: Long = 0L,
    val status: String = BookingStatus.PENDING_CONFIRMATION.name,
    val confirmationChannel: String = ConfirmationChannel.NONE.name,
    val assignedDriverName: String? = null,
    val assignedVehiclePlate: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val tripTypeEnum: TripType
        get() = TripType.entries.firstOrNull { it.name == tripType } ?: TripType.LOCAL

    val vehicleEnum: VehicleCategory
        get() = VehicleCategory.fromRaw(vehicleCategory)

    val statusEnum: BookingStatus
        get() = BookingStatus.fromRaw(status)

    val channelEnum: ConfirmationChannel
        get() = ConfirmationChannel.fromRaw(confirmationChannel)
}

@Keep
@IgnoreExtraProperties
data class ReferralReward(
    @DocumentId val id: String = "",
    val userId: String = "",
    val bookingId: String = "",
    val bookingRef: String = "",
    val rewardType: String = ReferralRewardType.APP_VERIFIED.name,
    val rewardAmount: Long = 5L,
    val referralCodeUsed: String = "",
    val referrerUid: String = "",
    val status: String = ReferralStatus.PENDING.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val typeEnum: ReferralRewardType
        get() = ReferralRewardType.fromRaw(rewardType) ?: ReferralRewardType.APP_VERIFIED

    val statusEnum: ReferralStatus
        get() = ReferralStatus.fromRaw(status)
}

@Keep
@IgnoreExtraProperties
data class DispatchSettings(
    @DocumentId val id: String = "",
    val userId: String = "",
    val dispatchPhone: String = "",
    val dispatchWhatsApp: String = "",
    val defaultCity: String = "Chennai",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class FareBreakdown(
    val ratePerKm: Long,
    val minimumFare: Long,
    val baseKmIncluded: Long,
    val distanceCharge: Long,
    val driverAllowance: Long,
    val totalEstimatedFare: Long,
    val isTariffConfigured: Boolean
)

object FareCalculator {
    fun calculate(
        tripType: TripType,
        distanceKm: Double,
        tariff: TariffConfig?
    ): FareBreakdown {
        val safeKm = distanceKm.coerceAtLeast(0.0)
        if (tariff == null) {
            return FareBreakdown(0L, 0L, 0L, 0L, 0L, 0L, isTariffConfigured = false)
        }
        return when (tripType) {
            TripType.LOCAL -> {
                val rate = tariff.localRatePerKm.coerceAtLeast(0L)
                val minFare = tariff.localMinFare.coerceAtLeast(0L)
                val baseKm = tariff.localBaseKm.coerceAtLeast(0L)
                val configured = rate > 0L || minFare > 0L
                val extraKm = max(0.0, safeKm - baseKm.toDouble())
                val distanceCharge = if (baseKm > 0L && minFare > 0L) {
                    minFare + (extraKm * rate).roundToLong()
                } else {
                    (safeKm * rate).roundToLong()
                }
                val total = max(minFare, distanceCharge)
                FareBreakdown(
                    ratePerKm = rate,
                    minimumFare = minFare,
                    baseKmIncluded = baseKm,
                    distanceCharge = (safeKm * rate).roundToLong(),
                    driverAllowance = 0L,
                    totalEstimatedFare = total,
                    isTariffConfigured = configured
                )
            }
            TripType.OUTSTATION -> {
                val rate = tariff.outstationRatePerKm.coerceAtLeast(0L)
                val minFare = tariff.outstationMinFare.coerceAtLeast(0L)
                val batta = tariff.outstationDriverBatta.coerceAtLeast(0L)
                val configured = rate > 0L || minFare > 0L
                val rawDist = (safeKm * rate).roundToLong()
                val basePlusDist = max(minFare, rawDist)
                val total = if (configured) basePlusDist + batta else 0L
                FareBreakdown(
                    ratePerKm = rate,
                    minimumFare = minFare,
                    baseKmIncluded = 0L,
                    distanceCharge = rawDist,
                    driverAllowance = batta,
                    totalEstimatedFare = total,
                    isTariffConfigured = configured
                )
            }
        }
    }

    fun haversineRoadKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        val straightKm = r * c
        // Tamil Nadu road factor approximation (~1.25x straight-line distance)
        return ((straightKm * 1.25) * 10.0).roundToLong() / 10.0
    }
}

data class TamilNaduPlace(
    val name: String,
    val address: String,
    val lat: Double,
    val lng: Double
)

object TamilNaduLocations {
    val cities = listOf(
        "Chennai", "Coimbatore", "Madurai", "Tiruchirappalli", "Salem",
        "Tirunelveli", "Erode", "Vellore", "Thanjavur", "Kanyakumari",
        "Ooty", "Kodaikanal", "Thoothukudi", "Tiruppur", "Hosur"
    )

    val popularHubs = listOf(
        TamilNaduPlace("Chennai Airport (MAA)", "Meenambakkam, Chennai, Tamil Nadu", 12.9941, 80.1709),
        TamilNaduPlace("CMBT Koyambedu", "Koyambedu Bus Terminus, Chennai, Tamil Nadu", 13.0694, 80.2055),
        TamilNaduPlace("T. Nagar Pondy Bazaar", "Thyagaraya Nagar, Chennai, Tamil Nadu", 13.0418, 80.2341),
        TamilNaduPlace("Chennai Central (MAS)", "Park Town, Chennai, Tamil Nadu", 13.0827, 80.2755),
        TamilNaduPlace("Coimbatore Junction", "Gopalapuram, Coimbatore, Tamil Nadu", 10.9974, 76.9667),
        TamilNaduPlace("Madurai Meenakshi Temple", "Madurai Main, Madurai, Tamil Nadu", 9.9195, 78.1193),
        TamilNaduPlace("Trichy Central Bus Stand", "Cantonment, Tiruchirappalli, Tamil Nadu", 10.7995, 78.6808),
        TamilNaduPlace("Salem New Bus Stand", "Meyyanur, Salem, Tamil Nadu", 11.6690, 78.1337),
        TamilNaduPlace("Vellore CMC Hospital", "Ida Scudder Road, Vellore, Tamil Nadu", 12.9245, 79.1353),
        TamilNaduPlace("Thanjavur Brihadeeswarar", "Membalam, Thanjavur, Tamil Nadu", 10.7828, 79.1318),
        TamilNaduPlace("Ooty Botanical Garden", "Vannarapettai, Udhagamandalam, Tamil Nadu", 11.4189, 76.7114),
        TamilNaduPlace("Kodaikanal Lake", "Kodaikanal, Dindigul, Tamil Nadu", 10.2340, 77.4865),
        TamilNaduPlace("Kanyakumari Triveni Sangam", "Kanyakumari, Tamil Nadu", 8.0780, 77.5510),
        TamilNaduPlace("Tirunelveli Junction", "Tirunelveli Town, Tamil Nadu", 8.7294, 77.7082)
    )
}
