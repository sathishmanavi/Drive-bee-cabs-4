package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DriveBeeRepository
import com.example.data.NominatimRepository
import com.example.model.ConfirmationChannel
import com.example.model.CustomerProfile
import com.example.model.DispatchSettings
import com.example.model.FareBreakdown
import com.example.model.FareCalculator
import com.example.model.ReferralCodeEntry
import com.example.model.ReferralReward
import com.example.model.ReferralRewardType
import com.example.model.ReferralStatus
import com.example.model.TamilNaduLocations
import com.example.model.TamilNaduPlace
import com.example.model.TariffConfig
import com.example.model.TaxiBooking
import com.example.model.TripType
import com.example.model.VehicleCategory
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class ReferralOption {
    NONE,
    APP_VERIFIED,
    CUSTOMER_TO_CUSTOMER
}

data class BookingDraftState(
    val tripType: TripType = TripType.LOCAL,
    val vehicleCategory: VehicleCategory = VehicleCategory.SEDAN,
    val pickupPlace: TamilNaduPlace? = TamilNaduLocations.popularHubs.first(),
    val dropPlace: TamilNaduPlace? = TamilNaduLocations.popularHubs.getOrNull(2),
    val distanceKmInput: String = "14.5",
    val suggestedMapKm: Double? = 14.5,
    val pickupDateMillis: Long = System.currentTimeMillis() + 30 * 60 * 1000L,
    val pickupHour: Int = Calendar.getInstance().apply { add(Calendar.MINUTE, 30) }.get(Calendar.HOUR_OF_DAY),
    val pickupMinute: Int = Calendar.getInstance().apply { add(Calendar.MINUTE, 30) }.get(Calendar.MINUTE),
    val referralOption: ReferralOption = ReferralOption.APP_VERIFIED,
    val friendCodeInput: String = "",
    val verifiedFriendEntry: ReferralCodeEntry? = null,
    val referralLookupMessage: String? = null,
    val isLookingUpReferral: Boolean = false
) {
    val formattedDateTime: String
        get() {
            val cal = Calendar.getInstance().apply {
                timeInMillis = pickupDateMillis
                set(Calendar.HOUR_OF_DAY, pickupHour)
                set(Calendar.MINUTE, pickupMinute)
                set(Calendar.SECOND, 0)
            }
            return SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US).format(Date(cal.timeInMillis))
        }

    val scheduledEpochMillis: Long
        get() {
            val cal = Calendar.getInstance().apply {
                timeInMillis = pickupDateMillis
                set(Calendar.HOUR_OF_DAY, pickupHour)
                set(Calendar.MINUTE, pickupMinute)
                set(Calendar.SECOND, 0)
            }
            return cal.timeInMillis
        }
}

data class ReferralSummary(
    val verifiedBalanceInr: Long = 0L,
    val pendingBalanceInr: Long = 0L,
    val verifiedCount: Int = 0,
    val pendingCount: Int = 0
)

class MainViewModel(
    private val repository: DriveBeeRepository,
    private val nominatimRepository: NominatimRepository,
    private val currentUserId: String
) : ViewModel() {

    val profileState: StateFlow<UiState<CustomerProfile?>> = repository.observeProfile(currentUserId)
        .map<CustomerProfile?, UiState<CustomerProfile?>> { UiState.Success(it) }
        .catch { error ->
            val fsError = unwrapFirestoreError(error)
            if (fsError == null && error is CancellationException) throw error
            val root = fsError ?: error
            Log.w(TAG, "Profile stream error", root)
            emit(UiState.Error(root.message ?: "Failed to load profile"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val tariffsState: StateFlow<UiState<Map<VehicleCategory, TariffConfig>>> =
        repository.observeTariffs(currentUserId)
            .map<List<TariffConfig>, UiState<Map<VehicleCategory, TariffConfig>>> { list ->
                val map = VehicleCategory.entries.associateWith { cat ->
                    list.firstOrNull { it.categoryEnum == cat } ?: TariffConfig(
                        userId = currentUserId,
                        vehicleCategory = cat.name
                    )
                }
                UiState.Success(map)
            }
            .catch { error ->
                val fsError = unwrapFirestoreError(error)
                if (fsError == null && error is CancellationException) throw error
                val root = fsError ?: error
                Log.w(TAG, "Tariffs stream error", root)
                emit(UiState.Error(root.message ?: "Failed to load tariffs"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val bookingsState: StateFlow<UiState<List<TaxiBooking>>> = repository.observeBookings(currentUserId)
        .map<List<TaxiBooking>, UiState<List<TaxiBooking>>> { UiState.Success(it) }
        .catch { error ->
            val fsError = unwrapFirestoreError(error)
            if (fsError == null && error is CancellationException) throw error
            val root = fsError ?: error
            Log.w(TAG, "Bookings stream error", root)
            emit(UiState.Error(root.message ?: "Failed to load bookings"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val referralsState: StateFlow<UiState<List<ReferralReward>>> = repository.observeReferrals(currentUserId)
        .map<List<ReferralReward>, UiState<List<ReferralReward>>> { UiState.Success(it) }
        .catch { error ->
            val fsError = unwrapFirestoreError(error)
            if (fsError == null && error is CancellationException) throw error
            val root = fsError ?: error
            Log.w(TAG, "Referrals stream error", root)
            emit(UiState.Error(root.message ?: "Failed to load referrals"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val dispatchSettingsState: StateFlow<UiState<DispatchSettings?>> =
        repository.observeDispatchSettings(currentUserId)
            .map<DispatchSettings?, UiState<DispatchSettings?>> { UiState.Success(it) }
            .catch { error ->
                val fsError = unwrapFirestoreError(error)
                if (fsError == null && error is CancellationException) throw error
                val root = fsError ?: error
                Log.w(TAG, "Settings stream error", root)
                emit(UiState.Error(root.message ?: "Failed to load settings"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val referralSummary: StateFlow<ReferralSummary> = referralsState
        .map { state ->
            val items = (state as? UiState.Success)?.data.orEmpty()
            val credited = items.filter { it.statusEnum == ReferralStatus.CREDITED }
            val pending = items.filter { it.statusEnum == ReferralStatus.PENDING }
            ReferralSummary(
                verifiedBalanceInr = credited.sumOf { it.rewardAmount },
                pendingBalanceInr = pending.sumOf { it.rewardAmount },
                verifiedCount = credited.size,
                pendingCount = pending.size
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), ReferralSummary())

    private val _bookingDraft = MutableStateFlow(BookingDraftState())
    val bookingDraft: StateFlow<BookingDraftState> = _bookingDraft.asStateFlow()

    val liveFareBreakdown: StateFlow<FareBreakdown> = combine(
        _bookingDraft,
        tariffsState
    ) { draft, tariffsUi ->
        val tariffs = (tariffsUi as? UiState.Success)?.data.orEmpty()
        val tariff = tariffs[draft.vehicleCategory]
        val km = draft.distanceKmInput.toDoubleOrNull() ?: 0.0
        FareCalculator.calculate(draft.tripType, km, tariff)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
        FareBreakdown(0L, 0L, 0L, 0L, 0L, 0L, isTariffConfigured = false)
    )

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    private val _confirmedBookingSheet = MutableStateFlow<TaxiBooking?>(null)
    val confirmedBookingSheet: StateFlow<TaxiBooking?> = _confirmedBookingSheet.asStateFlow()

    private val _mapSearchResults = MutableStateFlow<List<TamilNaduPlace>>(TamilNaduLocations.popularHubs)
    val mapSearchResults: StateFlow<List<TamilNaduPlace>> = _mapSearchResults.asStateFlow()

    private val _isSearchingMap = MutableStateFlow(false)
    val isSearchingMap: StateFlow<Boolean> = _isSearchingMap.asStateFlow()

    init {
        recalculateMapDistance()
    }

    fun clearActionMessage() {
        _actionMessage.value = null
    }

    fun dismissBookingSheet() {
        _confirmedBookingSheet.value = null
    }

    fun openBookingSheet(booking: TaxiBooking) {
        _confirmedBookingSheet.value = booking
    }

    fun setTripType(tripType: TripType) {
        _bookingDraft.update { it.copy(tripType = tripType) }
    }

    fun setVehicleCategory(category: VehicleCategory) {
        _bookingDraft.update { it.copy(vehicleCategory = category) }
    }

    fun setDistanceInput(input: String) {
        val filtered = input.filter { it.isDigit() || it == '.' }
        if (filtered.count { it == '.' } <= 1) {
            _bookingDraft.update { it.copy(distanceKmInput = filtered) }
        }
    }

    fun applySuggestedMapDistance() {
        val suggested = _bookingDraft.value.suggestedMapKm ?: return
        _bookingDraft.update { it.copy(distanceKmInput = String.format(Locale.US, "%.1f", suggested)) }
    }

    fun setPickupDate(millis: Long) {
        _bookingDraft.update { it.copy(pickupDateMillis = millis) }
    }

    fun setPickupTime(hour: Int, minute: Int) {
        _bookingDraft.update { it.copy(pickupHour = hour, pickupMinute = minute) }
    }

    fun setPickupPlace(place: TamilNaduPlace) {
        _bookingDraft.update { it.copy(pickupPlace = place) }
        recalculateMapDistance(autoFill = true)
    }

    fun setDropPlace(place: TamilNaduPlace) {
        _bookingDraft.update { it.copy(dropPlace = place) }
        recalculateMapDistance(autoFill = true)
    }

    fun swapLocations() {
        _bookingDraft.update { draft ->
            draft.copy(pickupPlace = draft.dropPlace, dropPlace = draft.pickupPlace)
        }
        recalculateMapDistance(autoFill = false)
    }

    private fun recalculateMapDistance(autoFill: Boolean = true) {
        val draft = _bookingDraft.value
        val p = draft.pickupPlace
        val d = draft.dropPlace
        if (p != null && d != null) {
            val km = FareCalculator.haversineRoadKm(p.lat, p.lng, d.lat, d.lng).coerceAtLeast(1.0)
            _bookingDraft.update {
                it.copy(
                    suggestedMapKm = km,
                    distanceKmInput = if (autoFill) String.format(Locale.US, "%.1f", km) else it.distanceKmInput
                )
            }
        }
    }

    fun searchPlaces(query: String) {
        viewModelScope.launch {
            _isSearchingMap.value = true
            _mapSearchResults.value = nominatimRepository.searchTamilNaduPlaces(query)
            _isSearchingMap.value = false
        }
    }

    fun pickCoordinatesOnMap(lat: Double, lng: Double, isPickup: Boolean) {
        viewModelScope.launch {
            _isSearchingMap.value = true
            val place = nominatimRepository.reverseGeocode(lat, lng)
            if (isPickup) setPickupPlace(place) else setDropPlace(place)
            _isSearchingMap.value = false
        }
    }

    fun setReferralOption(option: ReferralOption) {
        _bookingDraft.update {
            it.copy(
                referralOption = option,
                referralLookupMessage = if (option != ReferralOption.CUSTOMER_TO_CUSTOMER) null else it.referralLookupMessage
            )
        }
    }

    fun setFriendCodeInput(code: String) {
        val clean = code.uppercase(Locale.US).filter { it.isLetterOrDigit() }.take(12)
        _bookingDraft.update {
            it.copy(
                friendCodeInput = clean,
                verifiedFriendEntry = null,
                referralLookupMessage = null
            )
        }
    }

    fun verifyFriendReferralCode(ownCode: String?) {
        val code = _bookingDraft.value.friendCodeInput.trim().uppercase(Locale.US)
        if (code.length < 6) {
            _bookingDraft.update {
                it.copy(referralLookupMessage = "Enter at least 6 characters.", verifiedFriendEntry = null)
            }
            return
        }
        if (ownCode != null && code == ownCode) {
            _bookingDraft.update {
                it.copy(
                    referralLookupMessage = "You cannot apply your own referral code.",
                    verifiedFriendEntry = null
                )
            }
            return
        }
        viewModelScope.launch {
            _bookingDraft.update { it.copy(isLookingUpReferral = true, referralLookupMessage = null) }
            repository.lookupReferralCode(code).fold(
                onSuccess = { entry ->
                    if (entry == null) {
                        _bookingDraft.update {
                            it.copy(
                                isLookingUpReferral = false,
                                verifiedFriendEntry = null,
                                referralLookupMessage = "Code '$code' not found."
                            )
                        }
                    } else {
                        _bookingDraft.update {
                            it.copy(
                                isLookingUpReferral = false,
                                verifiedFriendEntry = entry,
                                referralLookupMessage = "Verified: ${entry.ownerFirstName} (₹10 pending reward)"
                            )
                        }
                    }
                },
                onFailure = { err ->
                    _bookingDraft.update {
                        it.copy(
                            isLookingUpReferral = false,
                            verifiedFriendEntry = null,
                            referralLookupMessage = err.message ?: "Unable to verify code."
                        )
                    }
                }
            )
        }
    }

    fun registerCustomer(
        fullName: String,
        mobile: String,
        email: String,
        city: String,
        friendCode: String?
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.registerCustomerProfile(fullName, mobile, email, city, friendCode).fold(
                onSuccess = {
                    _actionMessage.value = "Welcome to DRIVE BEE CABS! Profile verified."
                },
                onFailure = { err ->
                    _actionMessage.value = err.message ?: "Registration failed."
                }
            )
            _isBusy.value = false
        }
    }

    fun updateCustomerProfile(fullName: String, mobile: String, city: String) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.updateProfile(fullName, mobile, city).fold(
                onSuccess = { _actionMessage.value = "Profile updated." },
                onFailure = { err -> _actionMessage.value = err.message ?: "Failed to update profile." }
            )
            _isBusy.value = false
        }
    }

    fun saveTariff(config: TariffConfig) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.saveTariffConfig(config).fold(
                onSuccess = {
                    _actionMessage.value = "${config.categoryEnum.displayName} tariff updated."
                },
                onFailure = { err ->
                    _actionMessage.value = err.message ?: "Failed to save tariff."
                }
            )
            _isBusy.value = false
        }
    }

    fun saveDispatchSettings(phone: String, whatsapp: String, city: String) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.saveDispatchSettings(phone, whatsapp, city).fold(
                onSuccess = { _actionMessage.value = "Dispatch contact settings saved." },
                onFailure = { err -> _actionMessage.value = err.message ?: "Failed to save settings." }
            )
            _isBusy.value = false
        }
    }

    fun submitBooking(profile: CustomerProfile) {
        val draft = _bookingDraft.value
        val pickup = draft.pickupPlace
        val drop = draft.dropPlace
        val km = draft.distanceKmInput.toDoubleOrNull()

        if (pickup == null || drop == null) {
            _actionMessage.value = "Please select both pickup and drop locations on the map."
            return
        }
        if (km == null || km < 1.0 || km > 5000.0) {
            _actionMessage.value = "Enter a valid travel distance between 1 and 5000 KM."
            return
        }
        if (draft.scheduledEpochMillis < System.currentTimeMillis() - 10 * 60 * 1000L) {
            _actionMessage.value = "Please select today or a future pickup date and time."
            return
        }

        val rewardType: ReferralRewardType?
        val codeUsed: String?
        val referrerUid: String?
        when (draft.referralOption) {
            ReferralOption.NONE -> {
                rewardType = null
                codeUsed = null
                referrerUid = null
            }
            ReferralOption.APP_VERIFIED -> {
                rewardType = ReferralRewardType.APP_VERIFIED
                codeUsed = "DRIVEBEE"
                referrerUid = "DRIVEBEE_APP"
            }
            ReferralOption.CUSTOMER_TO_CUSTOMER -> {
                val entry = draft.verifiedFriendEntry
                if (entry == null) {
                    _actionMessage.value = "Please verify your friend's referral code first or choose App Referral."
                    return
                }
                rewardType = ReferralRewardType.CUSTOMER_TO_CUSTOMER
                codeUsed = entry.code
                referrerUid = entry.ownerUid
            }
        }

        val fare = liveFareBreakdown.value

        viewModelScope.launch {
            _isBusy.value = true
            repository.createBookingWithReferral(
                profile = profile,
                tripType = draft.tripType,
                vehicleCategory = draft.vehicleCategory,
                pickupAddress = "${pickup.name} - ${pickup.address}",
                pickupLat = pickup.lat,
                pickupLng = pickup.lng,
                dropAddress = "${drop.name} - ${drop.address}",
                dropLat = drop.lat,
                dropLng = drop.lng,
                distanceKm = km,
                ratePerKm = fare.ratePerKm,
                minimumFareApplied = fare.minimumFare,
                driverAllowance = fare.driverAllowance,
                estimatedFare = fare.totalEstimatedFare,
                pickupDateMillis = draft.scheduledEpochMillis,
                pickupDateLabel = draft.formattedDateTime,
                referralRewardType = rewardType,
                referralCodeUsed = codeUsed,
                referrerUid = referrerUid
            ).fold(
                onSuccess = { created ->
                    _confirmedBookingSheet.value = created
                    _actionMessage.value = "Booking ${created.bookingRef} created! Confirm via Call or WhatsApp."
                },
                onFailure = { err ->
                    _actionMessage.value = err.message ?: "Unable to create booking."
                }
            )
            _isBusy.value = false
        }
    }

    fun confirmBookingChannel(bookingId: String, channel: ConfirmationChannel) {
        viewModelScope.launch {
            repository.markConfirmationChannel(bookingId, channel).fold(
                onSuccess = {
                    _confirmedBookingSheet.update { current ->
                        if (current?.id == bookingId) {
                            current.copy(status = "CONFIRMED", confirmationChannel = channel.name)
                        } else current
                    }
                    _actionMessage.value = "Marked confirmed via ${channel.label}."
                },
                onFailure = { err ->
                    _actionMessage.value = err.message ?: "Unable to update confirmation."
                }
            )
        }
    }

    fun assignDriver(bookingId: String, driverName: String, plateNumber: String) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.assignDriver(bookingId, driverName, plateNumber).fold(
                onSuccess = { _actionMessage.value = "Driver & vehicle assigned." },
                onFailure = { err -> _actionMessage.value = err.message ?: "Failed to assign driver." }
            )
            _isBusy.value = false
        }
    }

    fun verifyAndCompleteTrip(bookingId: String) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.verifyAndCompleteBooking(bookingId).fold(
                onSuccess = {
                    _actionMessage.value = "Trip completed & eligible referral reward verified!"
                },
                onFailure = { err ->
                    _actionMessage.value = err.message ?: "Failed to verify trip."
                }
            )
            _isBusy.value = false
        }
    }

    fun cancelBooking(bookingId: String) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.cancelBooking(bookingId).fold(
                onSuccess = { _actionMessage.value = "Booking cancelled." },
                onFailure = { err -> _actionMessage.value = err.message ?: "Failed to cancel booking." }
            )
            _isBusy.value = false
        }
    }

    private fun unwrapFirestoreError(error: Throwable): FirebaseFirestoreException? =
        generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()

    private companion object {
        const val TAG = "MainViewModel"
        const val STOP_TIMEOUT_MS = 5000L
    }
}
