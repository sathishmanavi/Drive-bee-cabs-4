package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AirlineSeatReclineNormal
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Luggage
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.TripOrigin
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ConfirmationChannel
import com.example.model.CustomerProfile
import com.example.model.DispatchSettings
import com.example.model.FareBreakdown
import com.example.model.TamilNaduPlace
import com.example.model.TariffConfig
import com.example.model.TaxiBooking
import com.example.model.TripType
import com.example.model.VehicleCategory
import com.example.ui.BookingDraftState
import com.example.ui.ReferralOption
import com.example.ui.components.ConfirmationHelper
import com.example.ui.components.MiniRouteOsmPreview
import com.example.ui.components.OsmMapPickerDialog
import com.example.ui.theme.AmberPending
import com.example.ui.theme.AmberSurface
import com.example.ui.theme.BrushedSilver
import com.example.ui.theme.CardSlateBlue
import com.example.ui.theme.ChromeBorder
import com.example.ui.theme.DeepRoyalNavy
import com.example.ui.theme.ElectricRoyalBlue
import com.example.ui.theme.ElevatedSapphire
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.IceCobalt
import com.example.ui.theme.MidnightObsidian
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.PlatinumWhite
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingScreen(
    profile: CustomerProfile,
    draft: BookingDraftState,
    tariffs: Map<VehicleCategory, TariffConfig>,
    fareBreakdown: FareBreakdown,
    dispatchSettings: DispatchSettings?,
    mapSearchResults: List<TamilNaduPlace>,
    isSearchingMap: Boolean,
    isBusy: Boolean,
    onTripTypeChange: (TripType) -> Unit,
    onVehicleChange: (VehicleCategory) -> Unit,
    onSwapLocations: () -> Unit,
    onSelectPlace: (TamilNaduPlace, Boolean) -> Unit,
    onSearchMapPlaces: (String) -> Unit,
    onTapMapCoordinates: (Double, Double, Boolean) -> Unit,
    onDistanceChange: (String) -> Unit,
    onApplySuggestedDistance: () -> Unit,
    onDateSelected: (Long) -> Unit,
    onTimeSelected: (Int, Int) -> Unit,
    onReferralOptionChange: (ReferralOption) -> Unit,
    onFriendCodeChange: (String) -> Unit,
    onVerifyFriendCode: () -> Unit,
    onNavigateToTariff: () -> Unit,
    onSubmitBooking: () -> Unit,
    onOpenProfileDialog: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showOsmPicker by remember { mutableStateOf(false) }
    var pickingPickupFirst by remember { mutableStateOf(true) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Luxury Brand Top Card
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = ElevatedSapphire,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, ChromeBorder, RoundedCornerShape(22.dp))
        ) {
            Row(
                modifier = Modifier
                    .background(
                        Brush.horizontalGradient(
                            listOf(DeepRoyalNavy, CardSlateBlue)
                        )
                    )
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_launcher_art),
                    contentDescription = "Drive Bee Cabs Logo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, BrushedSilver.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "DRIVE BEE CABS",
                        style = MaterialTheme.typography.titleLarge,
                        color = PlatinumWhite
                    )
                    Text(
                        text = "Drive Bee Taxi • ${profile.city}, Tamil Nadu",
                        style = MaterialTheme.typography.bodySmall,
                        color = IceCobalt
                    )
                }
                Surface(
                    color = MidnightObsidian.copy(alpha = 0.7f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .border(1.dp, ChromeBorder, RoundedCornerShape(12.dp))
                        .clickable(onClick = onOpenProfileDialog)
                        .testTag("profile_badge_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Verified,
                            contentDescription = "Customer Profile",
                            tint = EmeraldSuccess,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = profile.fullName.substringBefore(" "),
                            style = MaterialTheme.typography.labelMedium,
                            color = PlatinumWhite,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Trip Type Toggle: Local vs Outstation
        Surface(
            color = DeepRoyalNavy,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, ChromeBorder, RoundedCornerShape(16.dp))
        ) {
            Row(
                modifier = Modifier.padding(6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                TripType.entries.forEach { type ->
                    val selected = draft.tripType == type
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) ElectricRoyalBlue else DeepRoyalNavy)
                            .clickable { onTripTypeChange(type) }
                            .padding(vertical = 10.dp, horizontal = 8.dp)
                            .testTag("trip_type_${type.name.lowercase()}")
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = type.label,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (selected) PlatinumWhite else BrushedSilver,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = type.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (selected) PlatinumWhite.copy(alpha = 0.85f) else MutedSilver,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Pickup & Drop Selection + OSM Mini Map
        Surface(
            color = ElevatedSapphire,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, ChromeBorder, RoundedCornerShape(20.dp))
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        LocationFieldCard(
                            label = "PICKUP LOCATION",
                            place = draft.pickupPlace,
                            isPickup = true,
                            onClick = {
                                pickingPickupFirst = true
                                showOsmPicker = true
                            },
                            modifier = Modifier.testTag("pickup_location_card")
                        )
                        LocationFieldCard(
                            label = "DROP LOCATION",
                            place = draft.dropPlace,
                            isPickup = false,
                            onClick = {
                                pickingPickupFirst = false
                                showOsmPicker = true
                            },
                            modifier = Modifier.testTag("drop_location_card")
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    IconButton(
                        onClick = onSwapLocations,
                        modifier = Modifier
                            .size(44.dp)
                            .background(CardSlateBlue, CircleShape)
                            .border(1.dp, ChromeBorder, CircleShape)
                            .testTag("swap_locations_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SwapVert,
                            contentDescription = "Swap pickup and drop locations",
                            tint = IceCobalt
                        )
                    }
                }

                MiniRouteOsmPreview(
                    pickup = draft.pickupPlace,
                    drop = draft.dropPlace,
                    suggestedKm = draft.suggestedMapKm,
                    onOpenFullMap = {
                        pickingPickupFirst = true
                        showOsmPicker = true
                    }
                )
            }
        }

        // Distance (KM) + Booking Date & Time
        Surface(
            color = ElevatedSapphire,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, ChromeBorder, RoundedCornerShape(20.dp))
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = draft.distanceKmInput,
                        onValueChange = onDistanceChange,
                        label = { Text("Travel Distance (KM)") },
                        suffix = { Text("KM", color = BrushedSilver) },
                        leadingIcon = { Icon(Icons.Filled.Route, contentDescription = null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = IceCobalt,
                            unfocusedBorderColor = ChromeBorder
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("distance_km_input")
                    )
                    if (draft.suggestedMapKm != null) {
                        OutlinedButton(
                            onClick = onApplySuggestedDistance,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(54.dp)
                        ) {
                            Text(
                                text = "Map\n${String.format(Locale.US, "%.1f", draft.suggestedMapKm)} km",
                                style = MaterialTheme.typography.labelSmall,
                                color = IceCobalt
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        color = CardSlateBlue,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .border(1.dp, ChromeBorder, RoundedCornerShape(14.dp))
                            .clickable { showDatePicker = true }
                            .testTag("pickup_date_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CalendarMonth,
                                contentDescription = "Pick date",
                                tint = IceCobalt,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text("Date", style = MaterialTheme.typography.bodySmall, color = MutedSilver)
                                Text(
                                    text = draft.formattedDateTime.substringBefore(","),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = PlatinumWhite
                                )
                            }
                        }
                    }

                    Surface(
                        color = CardSlateBlue,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .border(1.dp, ChromeBorder, RoundedCornerShape(14.dp))
                            .clickable { showTimePicker = true }
                            .testTag("pickup_time_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AccessTime,
                                contentDescription = "Pick time",
                                tint = IceCobalt,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text("Time", style = MaterialTheme.typography.bodySmall, color = MutedSilver)
                                Text(
                                    text = draft.formattedDateTime.substringAfter(", "),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = PlatinumWhite
                                )
                            }
                        }
                    }
                }
            }
        }

        // Select Your Car
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Select Your Car",
                    style = MaterialTheme.typography.titleLarge,
                    color = PlatinumWhite
                )
                TextButton(onClick = onNavigateToTariff) {
                    Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Edit Rates", color = IceCobalt)
                }
            }

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(vertical = 4.dp)
            ) {
                items(VehicleCategory.entries) { category ->
                    val selected = draft.vehicleCategory == category
                    val tariff = tariffs[category]
                    val rate = if (draft.tripType == TripType.LOCAL) {
                        tariff?.localRatePerKm ?: 0L
                    } else {
                        tariff?.outstationRatePerKm ?: 0L
                    }
                    Surface(
                        color = if (selected) CardSlateBlue else ElevatedSapphire,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .width(188.dp)
                            .border(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) IceCobalt else ChromeBorder,
                                shape = RoundedCornerShape(18.dp)
                            )
                            .clickable { onVehicleChange(category) }
                            .testTag("vehicle_card_${category.name.lowercase()}")
                    ) {
                        Column {
                            Image(
                                painter = painterResource(id = category.imageRes),
                                contentDescription = category.displayName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(106.dp)
                                    .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
                            )
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = category.displayName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PlatinumWhite,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = category.sampleModels,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedSilver,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(6.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Filled.AirlineSeatReclineNormal,
                                            contentDescription = null,
                                            tint = BrushedSilver,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(Modifier.width(3.dp))
                                        Text("${category.seats}", style = MaterialTheme.typography.labelSmall, color = BrushedSilver)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Filled.Luggage,
                                            contentDescription = null,
                                            tint = BrushedSilver,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(Modifier.width(3.dp))
                                        Text("${category.bags}", style = MaterialTheme.typography.labelSmall, color = BrushedSilver)
                                    }
                                    Spacer(Modifier.weight(1f))
                                    Text(
                                        text = if (rate > 0L) "₹$rate/km" else "Set Rate",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (rate > 0L) IceCobalt else AmberPending,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Referral Code Selection Card
        Surface(
            color = ElevatedSapphire,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, ChromeBorder, RoundedCornerShape(20.dp))
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.LocalOffer, contentDescription = null, tint = IceCobalt, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Referral Reward on This Booking",
                        style = MaterialTheme.typography.titleSmall,
                        color = PlatinumWhite
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = draft.referralOption == ReferralOption.APP_VERIFIED,
                        onClick = { onReferralOptionChange(ReferralOption.APP_VERIFIED) },
                        label = { Text("App Referral (₹5)") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ElectricRoyalBlue,
                            selectedLabelColor = PlatinumWhite
                        )
                    )
                    FilterChip(
                        selected = draft.referralOption == ReferralOption.CUSTOMER_TO_CUSTOMER,
                        onClick = { onReferralOptionChange(ReferralOption.CUSTOMER_TO_CUSTOMER) },
                        label = { Text("Friend Code (₹10)") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ElectricRoyalBlue,
                            selectedLabelColor = PlatinumWhite
                        )
                    )
                    FilterChip(
                        selected = draft.referralOption == ReferralOption.NONE,
                        onClick = { onReferralOptionChange(ReferralOption.NONE) },
                        label = { Text("None") }
                    )
                }
                if (draft.referralOption == ReferralOption.CUSTOMER_TO_CUSTOMER) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = draft.friendCodeInput,
                            onValueChange = onFriendCodeChange,
                            label = { Text("Enter Friend Referral Code") },
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = IceCobalt,
                                unfocusedBorderColor = ChromeBorder
                            ),
                            modifier = Modifier.weight(1f).testTag("booking_friend_code_input")
                        )
                        Button(
                            onClick = onVerifyFriendCode,
                            enabled = !draft.isLookingUpReferral,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(54.dp).testTag("verify_friend_code_button")
                        ) {
                            if (draft.isLookingUpReferral) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            } else {
                                Text("Verify")
                            }
                        }
                    }
                    if (draft.referralLookupMessage != null) {
                        Text(
                            text = draft.referralLookupMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (draft.verifiedFriendEntry != null) EmeraldSuccess else AmberPending
                        )
                    }
                } else if (draft.referralOption == ReferralOption.APP_VERIFIED) {
                    Text(
                        text = "₹5 reward stays pending until trip completion & verification.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedSilver
                    )
                }
            }
        }

        // Estimated Fare Breakdown Card
        Surface(
            color = CardSlateBlue,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, IceCobalt.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Estimated Trip Fare",
                        style = MaterialTheme.typography.titleMedium,
                        color = BrushedSilver
                    )
                    Text(
                        text = if (fareBreakdown.isTariffConfigured) "₹${fareBreakdown.totalEstimatedFare}" else "Tariff Not Set",
                        style = MaterialTheme.typography.headlineMedium,
                        color = if (fareBreakdown.isTariffConfigured) PlatinumWhite else AmberPending,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (!fareBreakdown.isTariffConfigured) {
                    Text(
                        text = "No rates invented — enter your actual per-KM rate and minimum fare in the Tariff tab to calculate exact fare.",
                        style = MaterialTheme.typography.bodySmall,
                        color = AmberPending
                    )
                    OutlinedButton(
                        onClick = onNavigateToTariff,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("configure_tariff_cta")
                    ) {
                        Text("Set ${draft.vehicleCategory.displayName} Tariff Rates", color = IceCobalt)
                    }
                } else {
                    HorizontalDivider(color = ChromeBorder)
                    FareRow("Rate per KM", "₹${fareBreakdown.ratePerKm} / km")
                    FareRow("Minimum Fare", "₹${fareBreakdown.minimumFare}")
                    if (fareBreakdown.baseKmIncluded > 0L) {
                        FareRow("Base Included KM", "${fareBreakdown.baseKmIncluded} km")
                    }
                    if (fareBreakdown.driverAllowance > 0L) {
                        FareRow("Outstation Driver Allowance", "₹${fareBreakdown.driverAllowance}")
                    }
                }

                val pendingRewardAmt = when (draft.referralOption) {
                    ReferralOption.APP_VERIFIED -> 5L
                    ReferralOption.CUSTOMER_TO_CUSTOMER -> if (draft.verifiedFriendEntry != null) 10L else 0L
                    ReferralOption.NONE -> 0L
                }
                if (pendingRewardAmt > 0L) {
                    Surface(
                        color = AmberSurface,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Eligible Referral Reward: ₹$pendingRewardAmt (Pending until trip verification)",
                            style = MaterialTheme.typography.bodySmall,
                            color = AmberPending,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        // Primary Book Now Button
        Button(
            onClick = onSubmitBooking,
            enabled = !isBusy,
            colors = ButtonDefaults.buttonColors(containerColor = ElectricRoyalBlue),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("book_cab_button")
        ) {
            if (isBusy) {
                CircularProgressIndicator(modifier = Modifier.size(22.dp), color = PlatinumWhite, strokeWidth = 2.dp)
            } else {
                Text(
                    text = "Book ${draft.vehicleCategory.displayName} Now",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(Modifier.height(12.dp))
    }

    if (showOsmPicker) {
        OsmMapPickerDialog(
            initialPickingPickup = pickingPickupFirst,
            pickup = draft.pickupPlace,
            drop = draft.dropPlace,
            searchResults = mapSearchResults,
            isSearching = isSearchingMap,
            onSearchQueryChange = onSearchMapPlaces,
            onSelectPlace = onSelectPlace,
            onTapMapCoordinates = onTapMapCoordinates,
            onDismiss = { showOsmPicker = false }
        )
    }

    if (showDatePicker) {
        val todayStart = remember {
            Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
        }
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = maxOf(draft.pickupDateMillis, todayStart),
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    return utcTimeMillis >= todayStart
                }
            }
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let(onDateSelected)
                    showDatePicker = false
                }) { Text("Confirm") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showTimePicker) {
        val timePickerState = rememberTimePickerState(
            initialHour = draft.pickupHour,
            initialMinute = draft.pickupMinute,
            is24Hour = false
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    onTimeSelected(timePickerState.hour, timePickerState.minute)
                    showTimePicker = false
                }) { Text("Set Time") }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text("Cancel") }
            },
            title = { Text("Select Pickup Time") },
            text = { TimePicker(state = timePickerState) }
        )
    }
}

@Composable
private fun LocationFieldCard(
    label: String,
    place: TamilNaduPlace?,
    isPickup: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = CardSlateBlue,
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, ChromeBorder, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (isPickup) Icons.Outlined.TripOrigin else Icons.Outlined.Flag,
                contentDescription = label,
                tint = if (isPickup) IceCobalt else EmeraldSuccess,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(10.dp))
            Column {
                Text(label, style = MaterialTheme.typography.labelSmall, color = MutedSilver)
                Text(
                    text = place?.name ?: "Tap to select on OpenStreetMap",
                    style = MaterialTheme.typography.titleSmall,
                    color = PlatinumWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun FareRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MutedSilver)
        Text(value, style = MaterialTheme.typography.bodyMedium, color = PlatinumWhite, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun BookingConfirmationDialog(
    booking: TaxiBooking,
    dispatchSettings: DispatchSettings?,
    onConfirmChannel: (String, ConfirmationChannel) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val dispatchPhone = dispatchSettings?.dispatchPhone.orEmpty()
    val dispatchWa = dispatchSettings?.dispatchWhatsApp.orEmpty().ifBlank { dispatchPhone }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DeepRoyalNavy,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = EmeraldSuccess)
                Spacer(Modifier.width(8.dp))
                Text("Booking Created", color = PlatinumWhite)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Ref: ${booking.bookingRef}",
                    style = MaterialTheme.typography.labelLarge,
                    color = IceCobalt
                )
                Text(
                    text = "${booking.vehicleEnum.displayName} (${booking.tripTypeEnum.label})",
                    style = MaterialTheme.typography.titleSmall,
                    color = PlatinumWhite
                )
                Text(
                    text = "From: ${booking.pickupAddress.substringBefore(" - ")}",
                    style = MaterialTheme.typography.bodySmall,
                    color = BrushedSilver
                )
                Text(
                    text = "To: ${booking.dropAddress.substringBefore(" - ")}",
                    style = MaterialTheme.typography.bodySmall,
                    color = BrushedSilver
                )
                Text(
                    text = "When: ${booking.pickupDateLabel} • ${booking.distanceKm} km",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedSilver
                )
                Text(
                    text = if (booking.estimatedFare > 0L) "Estimated Fare: ₹${booking.estimatedFare}" else "Fare: As per tariff",
                    style = MaterialTheme.typography.titleMedium,
                    color = PlatinumWhite,
                    fontWeight = FontWeight.Bold
                )
                if (booking.referralRewardAmount > 0L) {
                    Text(
                        text = "₹${booking.referralRewardAmount} referral reward pending verification",
                        style = MaterialTheme.typography.bodySmall,
                        color = AmberPending
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Confirm your trip immediately with Drive Bee Dispatch via Call or WhatsApp:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedSilver
                )
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        if (ConfirmationHelper.launchCallDispatch(context, dispatchPhone)) {
                            onConfirmChannel(booking.id, ConfirmationChannel.CALL)
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("confirm_call_button")
                ) {
                    Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Call")
                }
                Button(
                    onClick = {
                        if (ConfirmationHelper.launchWhatsAppBooking(context, dispatchWa, booking)) {
                            onConfirmChannel(booking.id, ConfirmationChannel.WHATSAPP)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess, contentColor = MidnightObsidian),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("confirm_whatsapp_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("WhatsApp", fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Done", color = BrushedSilver) }
        }
    )
}
