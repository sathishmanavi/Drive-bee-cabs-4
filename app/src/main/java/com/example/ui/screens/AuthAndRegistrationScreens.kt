package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.auth.onGoogleSignInClicked
import com.example.data.DriveBeeRepository
import com.example.model.TamilNaduLocations
import com.example.ui.theme.BrushedSilver
import com.example.ui.theme.ChromeBorder
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.DeepRoyalNavy
import com.example.ui.theme.ElectricRoyalBlue
import com.example.ui.theme.ElevatedSapphire
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.IceCobalt
import com.example.ui.theme.MidnightObsidian
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.PlatinumWhite

@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(MidnightObsidian, DeepRoyalNavy, MidnightObsidian)
                )
            )
            .statusBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 28.dp)
                .widthIn(max = 560.dp)
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Luxury Brand Emblem
            Box(
                modifier = Modifier
                    .size(116.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .border(2.dp, BrushedSilver.copy(alpha = 0.6f), RoundedCornerShape(28.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_launcher_art),
                    contentDescription = "Drive Bee Cabs Logo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(Modifier.height(20.dp))

            Text(
                text = "DRIVE BEE CABS",
                style = MaterialTheme.typography.displaySmall,
                color = PlatinumWhite,
                letterSpacing = 1.5.spOrDefault()
            )
            Text(
                text = "Drive Bee Taxi • Tamil Nadu Luxury Mobility",
                style = MaterialTheme.typography.titleSmall,
                color = IceCobalt,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(24.dp))

            // Showcase vehicle banner
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = ElevatedSapphire,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, ChromeBorder, RoundedCornerShape(22.dp))
            ) {
                Column {
                    Image(
                        painter = painterResource(id = R.drawable.img_car_premium),
                        contentDescription = "Luxury Drive Bee Fleet",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                    )
                    Column(modifier = Modifier.padding(16.dp)) {
                        FeatureRow(
                            icon = Icons.Filled.DirectionsCar,
                            title = "Local & Outstation Fleet",
                            subtitle = "Hatchback, Sedan, SUV & Premium Executive Cars"
                        )
                        Spacer(Modifier.height(10.dp))
                        FeatureRow(
                            icon = Icons.Filled.LocationOn,
                            title = "OpenStreetMap Pickup & Drop",
                            subtitle = "Interactive Tamil Nadu map pin & address search"
                        )
                        Spacer(Modifier.height(10.dp))
                        FeatureRow(
                            icon = Icons.Filled.Stars,
                            title = "Verified Referral Rewards",
                            subtitle = "₹5 app referral & ₹10 friend rewards on every completed trip"
                        )
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            if (errorMessage != null) {
                Surface(
                    color = CrimsonError.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .border(1.dp, CrimsonError.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                ) {
                    Text(
                        text = errorMessage!!,
                        style = MaterialTheme.typography.bodyMedium,
                        color = PlatinumWhite,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Button(
                onClick = {
                    errorMessage = null
                    isLoading = true
                    onGoogleSignInClicked(
                        context = context,
                        credentialManager = credentialManager,
                        onAuthSuccess = {
                            isLoading = false
                            onAuthSuccess()
                        },
                        onAuthError = { msg ->
                            isLoading = false
                            errorMessage = msg
                        },
                        scope = scope,
                        onAuthCancelled = {
                            isLoading = false
                        }
                    )
                },
                enabled = !isLoading,
                colors = ButtonDefaults.buttonColors(
                    containerColor = ElectricRoyalBlue,
                    contentColor = PlatinumWhite
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("google_sign_in_button")
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = PlatinumWhite,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(
                        imageVector = Icons.Filled.VerifiedUser,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "Sign in with Google",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            Text(
                text = "Secure Google Sign-In protects your bookings & referral wallet",
                style = MaterialTheme.typography.bodySmall,
                color = MutedSilver,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun FeatureRow(icon: ImageVector, title: String, subtitle: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .background(ElectricRoyalBlue.copy(alpha = 0.18f), CircleShape)
                .border(1.dp, IceCobalt.copy(alpha = 0.4f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = IceCobalt,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(Modifier.width(12.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = PlatinumWhite
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MutedSilver
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RegistrationScreen(
    defaultName: String,
    email: String,
    isBusy: Boolean,
    onRegister: (fullName: String, mobile: String, city: String, friendCode: String?) -> Unit,
    onSignOutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var fullName by remember(defaultName) { mutableStateOf(defaultName) }
    var mobile by remember { mutableStateOf("") }
    var selectedCity by remember { mutableStateOf("Chennai") }
    var friendCode by remember { mutableStateOf("") }
    var validationError by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(MidnightObsidian, DeepRoyalNavy))
            )
            .statusBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp)
                .widthIn(max = 580.dp)
                .align(Alignment.TopCenter)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "DRIVE BEE CABS",
                        style = MaterialTheme.typography.labelLarge,
                        color = IceCobalt
                    )
                    Text(
                        text = "Customer Registration",
                        style = MaterialTheme.typography.headlineMedium,
                        color = PlatinumWhite
                    )
                }
                Text(
                    text = "Switch Account",
                    style = MaterialTheme.typography.labelLarge,
                    color = BrushedSilver,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onSignOutClick)
                        .padding(8.dp)
                        .testTag("switch_account_button")
                )
            }

            Spacer(Modifier.height(6.dp))
            Text(
                text = "Register your mobile number to book cabs across Tamil Nadu and unlock ₹5 / ₹10 verified referral rewards.",
                style = MaterialTheme.typography.bodyMedium,
                color = MutedSilver
            )

            Spacer(Modifier.height(20.dp))

            Surface(
                color = ElevatedSapphire,
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, ChromeBorder, RoundedCornerShape(22.dp))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        label = { Text("Customer Full Name") },
                        leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = IceCobalt,
                            unfocusedBorderColor = ChromeBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reg_full_name_input")
                    )

                    Spacer(Modifier.height(14.dp))

                    OutlinedTextField(
                        value = mobile,
                        onValueChange = { input ->
                            val digits = input.filter { it.isDigit() }.take(10)
                            mobile = digits
                        },
                        label = { Text("Mobile Number (10 digits)") },
                        prefix = { Text("+91 ", color = BrushedSilver) },
                        leadingIcon = { Icon(Icons.Filled.PhoneAndroid, contentDescription = null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = IceCobalt,
                            unfocusedBorderColor = ChromeBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reg_mobile_input")
                    )

                    Spacer(Modifier.height(16.dp))

                    Text(
                        text = "Primary Tamil Nadu City",
                        style = MaterialTheme.typography.titleSmall,
                        color = BrushedSilver
                    )
                    Spacer(Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TamilNaduLocations.cities.take(9).forEach { city ->
                            FilterChip(
                                selected = selectedCity == city,
                                onClick = { selectedCity = city },
                                label = { Text(city) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ElectricRoyalBlue,
                                    selectedLabelColor = PlatinumWhite
                                )
                            )
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    OutlinedTextField(
                        value = friendCode,
                        onValueChange = { friendCode = it.uppercase().filter { c -> c.isLetterOrDigit() }.take(12) },
                        label = { Text("Friend Referral Code (Optional)") },
                        placeholder = { Text("e.g. DB84729A") },
                        leadingIcon = { Icon(Icons.Filled.Stars, contentDescription = null) },
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = IceCobalt,
                            unfocusedBorderColor = ChromeBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reg_referral_code_input")
                    )

                    if (email.isNotBlank()) {
                        Spacer(Modifier.height(10.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = EmeraldSuccess,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Google Account: $email",
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedSilver
                            )
                        }
                    }

                    if (validationError != null) {
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = validationError!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = CrimsonError
                        )
                    }

                    Spacer(Modifier.height(20.dp))

                    Button(
                        onClick = {
                            val cleanName = fullName.trim()
                            val validMobile = DriveBeeRepository.normalizeIndianMobile(mobile)
                            when {
                                cleanName.length < 2 -> validationError = "Enter your full name (at least 2 characters)."
                                validMobile == null -> validationError = "Enter a valid 10-digit Indian mobile number (starting with 6-9)."
                                else -> {
                                    validationError = null
                                    onRegister(cleanName, validMobile, selectedCity, friendCode.ifBlank { null })
                                }
                            }
                        },
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricRoyalBlue),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("complete_registration_button")
                    ) {
                        if (isBusy) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = PlatinumWhite,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text("Verify & Start Booking", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

private fun Double.spOrDefault() = androidx.compose.ui.unit.TextUnit(this.toFloat(), androidx.compose.ui.unit.TextUnitType.Sp)
