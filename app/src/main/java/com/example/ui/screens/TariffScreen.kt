package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Phone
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.model.DispatchSettings
import com.example.model.TariffConfig
import com.example.model.VehicleCategory
import com.example.ui.UiState
import com.example.ui.theme.AmberPending
import com.example.ui.theme.BrushedSilver
import com.example.ui.theme.CardSlateBlue
import com.example.ui.theme.ChromeBorder
import com.example.ui.theme.DeepRoyalNavy
import com.example.ui.theme.ElectricRoyalBlue
import com.example.ui.theme.ElevatedSapphire
import com.example.ui.theme.IceCobalt
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.PlatinumWhite

@Composable
fun TariffScreen(
    tariffsState: UiState<Map<VehicleCategory, TariffConfig>>,
    dispatchSettings: DispatchSettings?,
    onSaveTariff: (TariffConfig) -> Unit,
    onSaveDispatchSettings: (String, String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var editingTariff by remember { mutableStateOf<TariffConfig?>(null) }
    var showDispatchDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Text(
            text = "Tariff & Price List",
            style = MaterialTheme.typography.headlineMedium,
            color = PlatinumWhite
        )
        Text(
            text = "Editable per-KM rates & minimum fares — no invented business rates",
            style = MaterialTheme.typography.bodySmall,
            color = MutedSilver
        )
        Spacer(Modifier.height(12.dp))

        when (tariffsState) {
            is UiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = IceCobalt)
                }
            }
            is UiState.Error -> {
                Text(tariffsState.message, color = AmberPending)
            }
            is UiState.Success -> {
                val tariffsMap = tariffsState.data
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    item {
                        Surface(
                            color = CardSlateBlue,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, IceCobalt.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.Info, contentDescription = null, tint = IceCobalt)
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = "Tap Edit Rate on any vehicle class to set your actual DRIVE BEE CABS per-KM rates, minimum fares, and driver batta.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = BrushedSilver
                                )
                            }
                        }
                    }

                    items(VehicleCategory.entries) { cat ->
                        val cfg = tariffsMap[cat] ?: TariffConfig(vehicleCategory = cat.name)
                        TariffCard(
                            category = cat,
                            config = cfg,
                            onEditClick = { editingTariff = cfg }
                        )
                    }

                    item {
                        Surface(
                            color = ElevatedSapphire,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, ChromeBorder, RoundedCornerShape(18.dp))
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Phone, contentDescription = null, tint = IceCobalt)
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = "Dispatch Call & WhatsApp Settings",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = PlatinumWhite
                                    )
                                }
                                val phone = dispatchSettings?.dispatchPhone?.ifBlank { "Not configured" } ?: "Not configured"
                                val wa = dispatchSettings?.dispatchWhatsApp?.ifBlank { "Not configured" } ?: "Not configured"
                                Text(
                                    text = "Call Number: $phone\nWhatsApp Number: $wa",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = BrushedSilver
                                )
                                OutlinedButton(
                                    onClick = { showDispatchDialog = true },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth().testTag("edit_dispatch_contact_button")
                                ) {
                                    Text("Configure Dispatch Phone & WhatsApp", color = IceCobalt)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    editingTariff?.let { current ->
        EditTariffDialog(
            config = current,
            onDismiss = { editingTariff = null },
            onSave = { updated ->
                onSaveTariff(updated)
                editingTariff = null
            }
        )
    }

    if (showDispatchDialog) {
        EditDispatchDialog(
            current = dispatchSettings,
            onDismiss = { showDispatchDialog = false },
            onSave = { phone, wa, city ->
                onSaveDispatchSettings(phone, wa, city)
                showDispatchDialog = false
            }
        )
    }
}

@Composable
private fun TariffCard(
    category: VehicleCategory,
    config: TariffConfig,
    onEditClick: () -> Unit
) {
    Surface(
        color = ElevatedSapphire,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, ChromeBorder, RoundedCornerShape(20.dp))
            .testTag("tariff_card_${category.name.lowercase()}")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = category.imageRes),
                    contentDescription = category.displayName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(width = 88.dp, height = 60.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, ChromeBorder, RoundedCornerShape(12.dp))
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(category.displayName, style = MaterialTheme.typography.titleMedium, color = PlatinumWhite, fontWeight = FontWeight.Bold)
                    Text(category.sampleModels, style = MaterialTheme.typography.bodySmall, color = MutedSilver)
                    Text("${category.seats} Seats • ${category.bags} Bags", style = MaterialTheme.typography.labelSmall, color = IceCobalt)
                }
                OutlinedButton(
                    onClick = onEditClick,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("edit_tariff_${category.name.lowercase()}")
                ) {
                    Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Edit Rate")
                }
            }

            HorizontalDivider(color = ChromeBorder)

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                RateColumn(
                    title = "LOCAL TRIP",
                    rate = if (config.localRatePerKm > 0L) "₹${config.localRatePerKm}/km" else "Not Set",
                    minFare = if (config.localMinFare > 0L) "Min ₹${config.localMinFare} (${config.localBaseKm} km)" else "Min Not Set",
                    modifier = Modifier.weight(1f)
                )
                RateColumn(
                    title = "OUTSTATION",
                    rate = if (config.outstationRatePerKm > 0L) "₹${config.outstationRatePerKm}/km" else "Not Set",
                    minFare = if (config.outstationMinFare > 0L || config.outstationDriverBatta > 0L) {
                        "Min ₹${config.outstationMinFare} • Batta ₹${config.outstationDriverBatta}"
                    } else "Min Not Set",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun RateColumn(title: String, rate: String, minFare: String, modifier: Modifier = Modifier) {
    Surface(
        color = CardSlateBlue,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(title, style = MaterialTheme.typography.labelSmall, color = MutedSilver)
            Spacer(Modifier.height(2.dp))
            Text(
                text = rate,
                style = MaterialTheme.typography.titleMedium,
                color = if (rate == "Not Set") AmberPending else PlatinumWhite,
                fontWeight = FontWeight.Bold
            )
            Text(minFare, style = MaterialTheme.typography.bodySmall, color = BrushedSilver)
        }
    }
}

@Composable
private fun EditTariffDialog(
    config: TariffConfig,
    onDismiss: () -> Unit,
    onSave: (TariffConfig) -> Unit
) {
    var localRate by remember { mutableStateOf(if (config.localRatePerKm > 0) config.localRatePerKm.toString() else "") }
    var localMin by remember { mutableStateOf(if (config.localMinFare > 0) config.localMinFare.toString() else "") }
    var localBaseKm by remember { mutableStateOf(if (config.localBaseKm > 0) config.localBaseKm.toString() else "") }
    var outRate by remember { mutableStateOf(if (config.outstationRatePerKm > 0) config.outstationRatePerKm.toString() else "") }
    var outMin by remember { mutableStateOf(if (config.outstationMinFare > 0) config.outstationMinFare.toString() else "") }
    var outBatta by remember { mutableStateOf(if (config.outstationDriverBatta > 0) config.outstationDriverBatta.toString() else "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DeepRoyalNavy,
        title = { Text("Edit ${config.categoryEnum.displayName} Tariff", color = PlatinumWhite) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = localRate,
                    onValueChange = { localRate = it.filter(Char::isDigit).take(4) },
                    label = { Text("Local Rate (₹ per KM)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.testTag("dialog_local_rate_input")
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = localMin,
                        onValueChange = { localMin = it.filter(Char::isDigit).take(6) },
                        label = { Text("Local Min ₹") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("dialog_local_min_input")
                    )
                    OutlinedTextField(
                        value = localBaseKm,
                        onValueChange = { localBaseKm = it.filter(Char::isDigit).take(3) },
                        label = { Text("Base KM") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = outRate,
                    onValueChange = { outRate = it.filter(Char::isDigit).take(4) },
                    label = { Text("Outstation Rate (₹ per KM)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.testTag("dialog_outstation_rate_input")
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = outMin,
                        onValueChange = { outMin = it.filter(Char::isDigit).take(6) },
                        label = { Text("Outstation Min ₹") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = outBatta,
                        onValueChange = { outBatta = it.filter(Char::isDigit).take(5) },
                        label = { Text("Driver Batta ₹") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        config.copy(
                            localRatePerKm = localRate.toLongOrNull() ?: 0L,
                            localMinFare = localMin.toLongOrNull() ?: 0L,
                            localBaseKm = localBaseKm.toLongOrNull() ?: 0L,
                            outstationRatePerKm = outRate.toLongOrNull() ?: 0L,
                            outstationMinFare = outMin.toLongOrNull() ?: 0L,
                            outstationDriverBatta = outBatta.toLongOrNull() ?: 0L
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = ElectricRoyalBlue),
                modifier = Modifier.testTag("save_tariff_button")
            ) { Text("Save Tariff") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun EditDispatchDialog(
    current: DispatchSettings?,
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    var phone by remember { mutableStateOf(current?.dispatchPhone.orEmpty()) }
    var wa by remember { mutableStateOf(current?.dispatchWhatsApp.orEmpty()) }
    var city by remember { mutableStateOf(current?.defaultCity ?: "Chennai") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DeepRoyalNavy,
        title = { Text("Dispatch Contact Settings", color = PlatinumWhite) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it.filter { c -> c.isDigit() || c == '+' }.take(15) },
                    label = { Text("Dispatch Call Phone") },
                    placeholder = { Text("+919876543210") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.testTag("dispatch_phone_input")
                )
                OutlinedTextField(
                    value = wa,
                    onValueChange = { wa = it.filter { c -> c.isDigit() || c == '+' }.take(15) },
                    label = { Text("Dispatch WhatsApp Number") },
                    placeholder = { Text("+919876543210") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.testTag("dispatch_whatsapp_input")
                )
                OutlinedTextField(
                    value = city,
                    onValueChange = { city = it },
                    label = { Text("Default Tamil Nadu Hub") },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(phone, wa, city) },
                modifier = Modifier.testTag("save_dispatch_settings_button")
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
