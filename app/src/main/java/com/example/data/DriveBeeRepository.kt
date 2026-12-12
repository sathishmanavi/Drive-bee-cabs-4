package com.example.data

import android.content.Context
import com.example.R
import com.example.model.BookingStatus
import com.example.model.ConfirmationChannel
import com.example.model.CustomerProfile
import com.example.model.DispatchSettings
import com.example.model.ReferralCodeEntry
import com.example.model.ReferralReward
import com.example.model.ReferralRewardType
import com.example.model.ReferralStatus
import com.example.model.TariffConfig
import com.example.model.TaxiBooking
import com.example.model.TripType
import com.example.model.VehicleCategory
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

class DriveBeeRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google to continue.")
    }

    fun observeProfile(userId: String): Flow<CustomerProfile?> = flow {
        if (userId.isBlank()) {
            emit(null)
            return@flow
        }
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            CustomerProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else null
                }
                .catch { error ->
                    val fsErr = unwrapFirestoreException(error)
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(fsErr ?: error, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeTariffs(userId: String): Flow<List<TariffConfig>> = flow {
        if (userId.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "users/$userId/tariff_configs"
        emitAll(
            db.collection("users").document(userId).collection("tariff_configs")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        TariffConfig::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val fsErr = unwrapFirestoreException(error)
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeBookings(userId: String): Flow<List<TaxiBooking>> = flow {
        if (userId.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "users/$userId/bookings"
        emitAll(
            db.collection("users").document(userId).collection("bookings")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        TaxiBooking::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: (it.pickupDateMillis / 1000L) }
                }
                .catch { error ->
                    val fsErr = unwrapFirestoreException(error)
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeReferrals(userId: String): Flow<List<ReferralReward>> = flow {
        if (userId.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "users/$userId/referrals"
        emitAll(
            db.collection("users").document(userId).collection("referrals")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ReferralReward::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val fsErr = unwrapFirestoreException(error)
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeDispatchSettings(userId: String): Flow<DispatchSettings?> = flow {
        if (userId.isBlank()) {
            emit(null)
            return@flow
        }
        val path = "users/$userId/settings/dispatch"
        emitAll(
            db.collection("users").document(userId)
                .collection("settings").document("dispatch")
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            DispatchSettings::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else null
                }
                .catch { error ->
                    val fsErr = unwrapFirestoreException(error)
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(fsErr ?: error, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun lookupReferralCode(rawCode: String): Result<ReferralCodeEntry?> {
        val code = rawCode.trim().uppercase(Locale.US)
        val path = "referral_codes/$code"
        return try {
            val uid = requireUserId()
            require(code.matches(Regex("^[A-Z0-9]{6,12}$"))) {
                "Referral code must be 6-12 letters or digits."
            }
            val snap = db.collection("referral_codes").document(code).get().await()
            if (!snap.exists()) {
                return Result.success(null)
            }
            val entry = snap.toObject(
                ReferralCodeEntry::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            )
            if (entry != null && entry.ownerUid == uid) {
                return Result.failure(IllegalArgumentException("Self-referral is not allowed."))
            }
            Result.success(entry)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    suspend fun registerCustomerProfile(
        fullName: String,
        rawMobile: String,
        email: String,
        city: String,
        rawFriendCode: String?
    ): Result<CustomerProfile> {
        var currentPath = "users"
        return try {
            val uid = requireUserId()
            currentPath = "users/$uid"

            val cleanName = fullName.trim()
            require(cleanName.length in 2..80) { "Full name must be between 2 and 80 characters." }

            val normalizedMobile = normalizeIndianMobile(rawMobile)
                ?: throw IllegalArgumentException("Enter a valid 10-digit Indian mobile number.")

            val cleanCity = city.trim()
            require(cleanCity.length in 2..60) { "Select a valid Tamil Nadu city." }

            var referredByCode: String? = null
            var referredByUid: String? = null
            val friendCodeTrimmed = rawFriendCode?.trim()?.uppercase(Locale.US).orEmpty()
            if (friendCodeTrimmed.isNotEmpty()) {
                require(friendCodeTrimmed.matches(Regex("^[A-Z0-9]{6,12}$"))) {
                    "Referral code must be 6-12 alphanumeric characters."
                }
                val codeSnap = db.collection("referral_codes").document(friendCodeTrimmed).get().await()
                if (!codeSnap.exists()) {
                    throw IllegalArgumentException("Referral code '$friendCodeTrimmed' was not found.")
                }
                val entry = codeSnap.toObject(ReferralCodeEntry::class.java)
                if (entry == null || entry.ownerUid == uid) {
                    throw IllegalArgumentException("You cannot use your own referral code.")
                }
                referredByCode = entry.code
                referredByUid = entry.ownerUid
            }

            // Generate unique 8-char code: DB + 6 chars
            var generatedCode = generateReferralCode(uid)
            for (attempt in 0 until 3) {
                val existingCode = db.collection("referral_codes").document(generatedCode).get().await()
                if (!existingCode.exists()) break
                generatedCode = generateReferralCode(uid + attempt)
            }
            if (generatedCode == referredByCode) {
                generatedCode = generateReferralCode(uid + "X")
            }

            val firstName = cleanName.substringBefore(" ").take(40).ifBlank { "Customer" }

            val codePayload = mapOf(
                "code" to generatedCode,
                "ownerUid" to uid,
                "ownerFirstName" to firstName,
                "createdAt" to FieldValue.serverTimestamp()
            )

            val profilePayload = buildMap<String, Any?> {
                put("userId", uid)
                put("fullName", cleanName)
                put("mobileNumber", normalizedMobile)
                put("email", email.trim().take(120))
                put("city", cleanCity)
                put("referralCode", generatedCode)
                put("referredByCode", referredByCode)
                put("referredByUid", referredByUid)
                put("mobileVerified", true)
                put("createdAt", FieldValue.serverTimestamp())
                put("updatedAt", FieldValue.serverTimestamp())
            }.filterValues { it != null }

            val settingsPayload = mapOf(
                "userId" to uid,
                "dispatchPhone" to "",
                "dispatchWhatsApp" to "",
                "defaultCity" to cleanCity,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )

            val batch = db.batch()
            batch.set(db.collection("referral_codes").document(generatedCode), codePayload)
            batch.set(db.collection("users").document(uid), profilePayload)
            batch.set(
                db.collection("users").document(uid).collection("settings").document("dispatch"),
                settingsPayload
            )
            batch.commit().await()

            Result.success(
                CustomerProfile(
                    id = uid,
                    userId = uid,
                    fullName = cleanName,
                    mobileNumber = normalizedMobile,
                    email = email.trim(),
                    city = cleanCity,
                    referralCode = generatedCode,
                    referredByCode = referredByCode,
                    referredByUid = referredByUid,
                    mobileVerified = true
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, currentPath)
            Result.failure(e)
        }
    }

    suspend fun updateProfile(
        fullName: String,
        rawMobile: String,
        city: String
    ): Result<Unit> {
        var path = "users"
        return try {
            val uid = requireUserId()
            path = "users/$uid"
            val cleanName = fullName.trim()
            require(cleanName.length in 2..80) { "Full name must be between 2 and 80 characters." }
            val normalizedMobile = normalizeIndianMobile(rawMobile)
                ?: throw IllegalArgumentException("Enter a valid 10-digit Indian mobile number.")
            val cleanCity = city.trim()
            require(cleanCity.length in 2..60) { "Select a valid Tamil Nadu city." }

            db.collection("users").document(uid).update(
                mapOf(
                    "fullName" to cleanName,
                    "mobileNumber" to normalizedMobile,
                    "city" to cleanCity,
                    "mobileVerified" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun saveTariffConfig(config: TariffConfig): Result<Unit> {
        var path = "tariff_configs"
        return try {
            val uid = requireUserId()
            val cat = config.categoryEnum.name
            path = "users/$uid/tariff_configs/$cat"
            val docRef = db.collection("users").document(uid)
                .collection("tariff_configs").document(cat)

            val exists = docRef.get().await().exists()
            if (exists) {
                docRef.update(
                    mapOf(
                        "localRatePerKm" to config.localRatePerKm.coerceIn(0L, 5000L),
                        "localMinFare" to config.localMinFare.coerceIn(0L, 100000L),
                        "localBaseKm" to config.localBaseKm.coerceIn(0L, 500L),
                        "outstationRatePerKm" to config.outstationRatePerKm.coerceIn(0L, 5000L),
                        "outstationMinFare" to config.outstationMinFare.coerceIn(0L, 200000L),
                        "outstationDriverBatta" to config.outstationDriverBatta.coerceIn(0L, 20000L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "vehicleCategory" to cat,
                        "localRatePerKm" to config.localRatePerKm.coerceIn(0L, 5000L),
                        "localMinFare" to config.localMinFare.coerceIn(0L, 100000L),
                        "localBaseKm" to config.localBaseKm.coerceIn(0L, 500L),
                        "outstationRatePerKm" to config.outstationRatePerKm.coerceIn(0L, 5000L),
                        "outstationMinFare" to config.outstationMinFare.coerceIn(0L, 200000L),
                        "outstationDriverBatta" to config.outstationDriverBatta.coerceIn(0L, 20000L),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun saveDispatchSettings(
        dispatchPhone: String,
        dispatchWhatsApp: String,
        defaultCity: String
    ): Result<Unit> {
        var path = "settings/dispatch"
        return try {
            val uid = requireUserId()
            path = "users/$uid/settings/dispatch"
            val docRef = db.collection("users").document(uid)
                .collection("settings").document("dispatch")
            val exists = docRef.get().await().exists()
            val cleanPhone = dispatchPhone.trim().take(20)
            val cleanWa = dispatchWhatsApp.trim().take(20)
            val cleanCity = defaultCity.trim().ifBlank { "Chennai" }.take(60)
            if (exists) {
                docRef.update(
                    mapOf(
                        "dispatchPhone" to cleanPhone,
                        "dispatchWhatsApp" to cleanWa,
                        "defaultCity" to cleanCity,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "dispatchPhone" to cleanPhone,
                        "dispatchWhatsApp" to cleanWa,
                        "defaultCity" to cleanCity,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun createBookingWithReferral(
        profile: CustomerProfile,
        tripType: TripType,
        vehicleCategory: VehicleCategory,
        pickupAddress: String,
        pickupLat: Double,
        pickupLng: Double,
        dropAddress: String,
        dropLat: Double,
        dropLng: Double,
        distanceKm: Double,
        ratePerKm: Long,
        minimumFareApplied: Long,
        driverAllowance: Long,
        estimatedFare: Long,
        pickupDateMillis: Long,
        pickupDateLabel: String,
        referralRewardType: ReferralRewardType?,
        referralCodeUsed: String?,
        referrerUid: String?
    ): Result<TaxiBooking> {
        var path = "bookings"
        return try {
            val uid = requireUserId()
            require(profile.mobileVerified && profile.mobileNumber.isNotBlank()) {
                "Complete mobile number registration before booking."
            }
            val cleanPickup = pickupAddress.trim().take(240)
            val cleanDrop = dropAddress.trim().take(240)
            require(cleanPickup.length >= 3 && cleanDrop.length >= 3) {
                "Select both pickup and drop locations."
            }
            require(distanceKm in 1.0..5000.0) {
                "Travel distance must be between 1 and 5000 KM."
            }

            val bookingDocRef = db.collection("users").document(uid)
                .collection("bookings").document()
            path = bookingDocRef.path

            val dateTag = SimpleDateFormat("yyMMdd", Locale.US).format(Date())
            val randDigits = Random.nextInt(1000, 9999)
            val bookingRef = "DBC-$dateTag-$randDigits"

            val rewardAmount = referralRewardType?.amountInr ?: 0L
            val resolvedCode = when (referralRewardType) {
                ReferralRewardType.APP_VERIFIED -> "DRIVEBEE"
                ReferralRewardType.CUSTOMER_TO_CUSTOMER ->
                    referralCodeUsed?.trim()?.uppercase(Locale.US)?.takeIf { it.isNotEmpty() }
                null -> null
            }
            val resolvedReferrerUid = when (referralRewardType) {
                ReferralRewardType.APP_VERIFIED -> "DRIVEBEE_APP"
                ReferralRewardType.CUSTOMER_TO_CUSTOMER ->
                    referrerUid?.takeIf { it.isNotBlank() && it != uid }
                null -> null
            }

            if (referralRewardType == ReferralRewardType.CUSTOMER_TO_CUSTOMER &&
                (resolvedCode == null || resolvedReferrerUid == null || resolvedCode == profile.referralCode)
            ) {
                throw IllegalArgumentException("Valid friend referral code is required for ₹10 reward.")
            }

            val bookingPayload = buildMap<String, Any?> {
                put("userId", uid)
                put("bookingRef", bookingRef)
                put("customerName", profile.fullName.trim().take(80))
                put("customerMobile", profile.mobileNumber)
                put("tripType", tripType.name)
                put("vehicleCategory", vehicleCategory.name)
                put("pickupAddress", cleanPickup)
                put("pickupLat", pickupLat)
                put("pickupLng", pickupLng)
                put("dropAddress", cleanDrop)
                put("dropLat", dropLat)
                put("dropLng", dropLng)
                put("distanceKm", distanceKm)
                put("ratePerKm", ratePerKm.coerceIn(0L, 5000L))
                put("minimumFareApplied", minimumFareApplied.coerceIn(0L, 200000L))
                put("driverAllowance", driverAllowance.coerceIn(0L, 20000L))
                put("estimatedFare", estimatedFare.coerceIn(0L, 5000000L))
                put("pickupDateMillis", pickupDateMillis)
                put("pickupDateLabel", pickupDateLabel.take(60))
                put("referralCodeUsed", resolvedCode)
                put("referrerUid", resolvedReferrerUid)
                put("referralRewardType", referralRewardType?.name)
                put("referralRewardAmount", rewardAmount)
                put("status", BookingStatus.PENDING_CONFIRMATION.name)
                put("confirmationChannel", ConfirmationChannel.NONE.name)
                put("createdAt", FieldValue.serverTimestamp())
                put("updatedAt", FieldValue.serverTimestamp())
            }.filterValues { it != null }

            val batch = db.batch()
            batch.set(bookingDocRef, bookingPayload)

            if (referralRewardType != null && resolvedCode != null && resolvedReferrerUid != null) {
                val referralDocRef = db.collection("users").document(uid)
                    .collection("referrals").document(bookingDocRef.id)
                val referralPayload = mapOf(
                    "userId" to uid,
                    "bookingId" to bookingDocRef.id,
                    "bookingRef" to bookingRef,
                    "rewardType" to referralRewardType.name,
                    "rewardAmount" to rewardAmount,
                    "referralCodeUsed" to resolvedCode,
                    "referrerUid" to resolvedReferrerUid,
                    "status" to ReferralStatus.PENDING.name,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                batch.set(referralDocRef, referralPayload)
            }

            batch.commit().await()

            Result.success(
                TaxiBooking(
                    id = bookingDocRef.id,
                    userId = uid,
                    bookingRef = bookingRef,
                    customerName = profile.fullName,
                    customerMobile = profile.mobileNumber,
                    tripType = tripType.name,
                    vehicleCategory = vehicleCategory.name,
                    pickupAddress = cleanPickup,
                    pickupLat = pickupLat,
                    pickupLng = pickupLng,
                    dropAddress = cleanDrop,
                    dropLat = dropLat,
                    dropLng = dropLng,
                    distanceKm = distanceKm,
                    ratePerKm = ratePerKm,
                    minimumFareApplied = minimumFareApplied,
                    driverAllowance = driverAllowance,
                    estimatedFare = estimatedFare,
                    pickupDateMillis = pickupDateMillis,
                    pickupDateLabel = pickupDateLabel,
                    referralCodeUsed = resolvedCode,
                    referrerUid = resolvedReferrerUid,
                    referralRewardType = referralRewardType?.name,
                    referralRewardAmount = rewardAmount,
                    status = BookingStatus.PENDING_CONFIRMATION.name,
                    confirmationChannel = ConfirmationChannel.NONE.name
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun markConfirmationChannel(bookingId: String, channel: ConfirmationChannel): Result<Unit> {
        var path = "bookings/$bookingId"
        return try {
            val uid = requireUserId()
            require(bookingId.isNotBlank())
            require(channel == ConfirmationChannel.CALL || channel == ConfirmationChannel.WHATSAPP)
            val docRef = db.collection("users").document(uid).collection("bookings").document(bookingId)
            path = docRef.path
            docRef.update(
                mapOf(
                    "status" to BookingStatus.CONFIRMED.name,
                    "confirmationChannel" to channel.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun assignDriver(
        bookingId: String,
        driverName: String,
        vehiclePlate: String
    ): Result<Unit> {
        var path = "bookings/$bookingId"
        return try {
            val uid = requireUserId()
            val cleanDriver = driverName.trim().take(80)
            val cleanPlate = vehiclePlate.trim().uppercase(Locale.US).take(24)
            require(cleanDriver.isNotEmpty() && cleanPlate.isNotEmpty()) {
                "Enter both driver name and vehicle registration number."
            }
            val docRef = db.collection("users").document(uid).collection("bookings").document(bookingId)
            path = docRef.path
            docRef.update(
                mapOf(
                    "assignedDriverName" to cleanDriver,
                    "assignedVehiclePlate" to cleanPlate,
                    "status" to BookingStatus.CONFIRMED.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun verifyAndCompleteBooking(bookingId: String): Result<Unit> {
        var path = "bookings/$bookingId"
        return try {
            val uid = requireUserId()
            require(bookingId.isNotBlank())
            val bookingRef = db.collection("users").document(uid).collection("bookings").document(bookingId)
            val referralRef = db.collection("users").document(uid).collection("referrals").document(bookingId)
            path = bookingRef.path

            val referralSnap = referralRef.get().await()
            val batch = db.batch()
            batch.update(
                bookingRef,
                mapOf(
                    "status" to BookingStatus.COMPLETED.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (referralSnap.exists() && referralSnap.getString("status") == ReferralStatus.PENDING.name) {
                batch.update(
                    referralRef,
                    mapOf(
                        "status" to ReferralStatus.CREDITED.name,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun cancelBooking(bookingId: String): Result<Unit> {
        var path = "bookings/$bookingId"
        return try {
            val uid = requireUserId()
            require(bookingId.isNotBlank())
            val bookingRef = db.collection("users").document(uid).collection("bookings").document(bookingId)
            val referralRef = db.collection("users").document(uid).collection("referrals").document(bookingId)
            path = bookingRef.path

            val referralSnap = referralRef.get().await()
            val batch = db.batch()
            batch.update(
                bookingRef,
                mapOf(
                    "status" to BookingStatus.CANCELLED.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (referralSnap.exists() && referralSnap.getString("status") == ReferralStatus.PENDING.name) {
                batch.update(
                    referralRef,
                    mapOf(
                        "status" to ReferralStatus.CANCELLED.name,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    companion object {
        fun normalizeIndianMobile(raw: String): String? {
            val digits = raw.filter { it.isDigit() }
            val tenDigits = when {
                digits.length == 10 -> digits
                digits.length == 12 && digits.startsWith("91") -> digits.substring(2)
                else -> return null
            }
            return if (tenDigits.matches(Regex("^[6-9][0-9]{9}$"))) tenDigits else null
        }

        private fun generateReferralCode(seed: String): String {
            val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
            val hashPart = seed.hashCode().let { h ->
                val abs = if (h == Int.MIN_VALUE) 1 else kotlin.math.abs(h)
                buildString {
                    var v = abs
                    repeat(3) {
                        append(chars[v % chars.length])
                        v /= chars.length
                    }
                }
            }
            val randPart = buildString {
                repeat(3) { append(chars[Random.nextInt(chars.length)]) }
            }
            return "DB$hashPart$randPart"
        }

        fun unwrapFirestoreException(error: Throwable): FirebaseFirestoreException? =
            generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
    }
}
