package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.PersonAdd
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.BookingStatus
import com.example.model.ConfirmationChannel
import com.example.model.DispatchSettings
import com.example.model.TaxiBooking
import com.example.ui.UiState
import com.example.ui.components.ConfirmationHelper
import com.example.ui.theme.AmberPending
import com.example.ui.theme.AmberSurface
import com.example.ui.theme.BrushedSilver
import com.example.ui.theme.CardSlateBlue
import com.example.ui.theme.ChromeBorder
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.CrimsonSurface
import com.example.ui.theme.DeepRoyalNavy
import com.example.ui.theme.ElectricRoyalBlue
import com.example.ui.theme.ElevatedSapphire
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.EmeraldSurface
import com.example.ui.theme.IceCobalt
import com.example.ui.theme.MidnightObsidian
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.PlatinumWhite

@Composable
fun MyBookingsScreen(
    bookingsState: UiState<List<TaxiBooking>>,
    dispatchSettings: DispatchSettings?,
    onConfirmChannel: (String, ConfirmationChannel) -> Unit,
    onAssignDriver: (String, String, String) -> Unit,
    onVerifyAndComplete: (String) -> Unit,
    onCancelBooking: (String) -> Unit,
    onGoToBookTab: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var driverDialogBooking by remember { mutableStateOf<TaxiBooking?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Text(
            text = "My Bookings",
            style = MaterialTheme.typography.headlineMedium,
            color = PlatinumWhite
        )
        Text(
            text = "Track trip status, dispatch confirmation & verified rewards",
            style = MaterialTheme.typography.bodySmall,
            color = MutedSilver
        )
        Spacer(Modifier.height(12.dp))

        when (bookingsState) {
            is UiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = IceCobalt)
                }
            }
            is UiState.Error -> {
                Surface(
                    color = CrimsonSurface,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = bookingsState.message,
                        color = PlatinumWhite,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
            is UiState.Success -> {
                val bookings = bookingsState.data
                if (bookings.isEmpty()) {
                    Surface(
                        color = ElevatedSapphire,
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, ChromeBorder, RoundedCornerShape(22.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Filled.DirectionsCar,
                                contentDescription = null,
                                tint = IceCobalt,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = "No Cab Bookings Yet",
                                style = MaterialTheme.typography.titleLarge,
                                color = PlatinumWhite
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Book your first Local or Outstation ride across Tamil Nadu.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedSilver
                            )
                            Spacer(Modifier.height(16.dp))
                            Button(
                                onClick = onGoToBookTab,
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricRoyalBlue),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Book a Cab")
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        items(bookings, key = { it.id }) { booking ->
                            BookingCard(
                                booking = booking,
                                onCallConfirm = {
                                    val phone = dispatchSettings?.dispatchPhone.orEmpty()
                                    if (ConfirmationHelper.launchCallDispatch(context, phone)) {
                                        onConfirmChannel(booking.id, ConfirmationChannel.CALL)
                                    }
                                },
                                onWhatsAppConfirm = {
                                    val wa = dispatchSettings?.dispatchWhatsApp.orEmpty()
                                        .ifBlank { dispatchSettings?.dispatchPhone.orEmpty() }
                                    if (ConfirmationHelper.launchWhatsAppBooking(context, wa, booking)) {
                                        onConfirmChannel(booking.id, ConfirmationChannel.WHATSAPP)
                                    }
                                },
                                onAssignDriverClick = { driverDialogBooking = booking },
                                onVerifyComplete = { onVerifyAndComplete(booking.id) },
                                onCancel = { onCancelBooking(booking.id) }
                            )
                        }
                    }
                }
            }
        }
    }

    driverDialogBooking?.let { booking ->
        AssignDriverDialog(
            booking = booking,
            onDismiss = { driverDialogBooking = null },
            onSave = { driverName, plate ->
                onAssignDriver(booking.id, driverName, plate)
                driverDialogBooking = null
            }
        )
    }
}

@Composable
private fun BookingCard(
    booking: TaxiBooking,
    onCallConfirm: () -> Unit,
    onWhatsAppConfirm: () -> Unit,
    onAssignDriverClick: () -> Unit,
    onVerifyComplete: () -> Unit,
    onCancel: () -> Unit
) {
    val status = booking.statusEnum
    val (statusBg, statusFg) = when (status) {
        BookingStatus.PENDING_CONFIRMATION -> AmberSurface to AmberPending
        BookingStatus.CONFIRMED -> ElectricRoyalBlue.copy(alpha = 0.25f) to IceCobalt
        BookingStatus.COMPLETED -> EmeraldSurface to EmeraldSuccess
        BookingStatus.CANCELLED -> CrimsonSurface to CrimsonError
    }
    val isActive = status == BookingStatus.PENDING_CONFIRMATION || status == BookingStatus.CONFIRMED

    Surface(
        color = ElevatedSapphire,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, ChromeBorder, RoundedCornerShape(20.dp))
            .testTag("booking_card_${booking.bookingRef}")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            // Top Row: Ref + Status Chip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = booking.bookingRef,
                    style = MaterialTheme.typography.labelLarge,
                    color = IceCobalt
                )
                Surface(color = statusBg, shape = RoundedCornerShape(10.dp)) {
                    Text(
                        text = status.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = statusFg,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            // Vehicle & Route Row
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = booking.vehicleEnum.imageRes),
                    contentDescription = booking.vehicleEnum.displayName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(width = 88.dp, height = 62.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, ChromeBorder, RoundedCornerShape(12.dp))
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${booking.vehicleEnum.displayName} • ${booking.tripTypeEnum.label}",
                        style = MaterialTheme.typography.titleSmall,
                        color = PlatinumWhite
                    )
                    Text(
                        text = "${booking.pickupAddress.substringBefore(" - ")} → ${booking.dropAddress.substringBefore(" - ")}",
                        style = MaterialTheme.typography.bodySmall,
                        color = BrushedSilver,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${booking.pickupDateLabel} • ${booking.distanceKm} km",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedSilver
                    )
                }
            }

            // Fare & Referral Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Estimated Fare", style = MaterialTheme.typography.bodySmall, color = MutedSilver)
                    Text(
                        text = if (booking.estimatedFare > 0L) "₹${booking.estimatedFare}" else "As per tariff",
                        style = MaterialTheme.typography.titleMedium,
                        color = PlatinumWhite,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (booking.referralRewardAmount > 0L) {
                    val rewardLabel = if (status == BookingStatus.COMPLETED) {
                        "₹${booking.referralRewardAmount} Reward Verified"
                    } else if (status == BookingStatus.CANCELLED) {
                        "Reward Cancelled"
                    } else {
                        "₹${booking.referralRewardAmount} Reward Pending"
                    }
                    Surface(
                        color = if (status == BookingStatus.COMPLETED) EmeraldSurface else AmberSurface,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = rewardLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (status == BookingStatus.COMPLETED) EmeraldSuccess else AmberPending,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            if (!booking.assignedDriverName.isNullOrBlank()) {
                Surface(
                    color = CardSlateBlue,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Driver: ${booking.assignedDriverName} (${booking.assignedVehiclePlate.orEmpty()})",
                        style = MaterialTheme.typography.bodySmall,
                        color = BrushedSilver,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            if (isActive) {
                HorizontalDivider(color = ChromeBorder)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onCallConfirm,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Call")
                    }
                    Button(
                        onClick = onWhatsAppConfirm,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldSuccess,
                            contentColor = MidnightObsidian
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("WhatsApp", fontWeight = FontWeight.Bold)
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextButton(
                        onClick = onAssignDriverClick,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Driver", color = IceCobalt)
                    }
                    TextButton(
                        onClick = onVerifyComplete,
                        modifier = Modifier.weight(1.2f).testTag("verify_complete_button_${booking.bookingRef}")
                    ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Complete Trip", color = EmeraldSuccess)
                    }
                    TextButton(
                        onClick = onCancel,
                        modifier = Modifier.weight(0.9f)
                    ) {
                        Icon(Icons.Filled.Cancel, contentDescription = null, tint = CrimsonError, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Cancel", color = CrimsonError)
                    }
                }
            }
        }
    }
}

@Composable
private fun AssignDriverDialog(
    booking: TaxiBooking,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var driverName by remember { mutableStateOf(booking.assignedDriverName.orEmpty()) }
    var vehiclePlate by remember { mutableStateOf(booking.assignedVehiclePlate.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DeepRoyalNavy,
        title = { Text("Assign Driver & Vehicle", color = PlatinumWhite) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Supports assigning fleet cars & drivers to ${booking.bookingRef}.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedSilver
                )
                OutlinedTextField(
                    value = driverName,
                    onValueChange = { driverName = it },
                    label = { Text("Driver Name") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = vehiclePlate,
                    onValueChange = { vehiclePlate = it.uppercase() },
                    label = { Text("Vehicle Number (e.g. TN01AB1234)") },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (driverName.isNotBlank() && vehiclePlate.isNotBlank()) {
                        onSave(driverName, vehiclePlate)
                    }
                }
            ) { Text("Assign") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
