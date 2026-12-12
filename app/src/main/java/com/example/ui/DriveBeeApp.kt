package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.outlined.ListAlt
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.PriceChange
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.PriceChange
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.auth.attemptAutoSignIn
import com.example.auth.signOut
import com.example.data.DriveBeeRepository
import com.example.data.NominatimRepository
import com.example.model.CustomerProfile
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BookingConfirmationDialog
import com.example.ui.screens.BookingScreen
import com.example.ui.screens.MyBookingsScreen
import com.example.ui.screens.ReferralsScreen
import com.example.ui.screens.RegistrationScreen
import com.example.ui.screens.TariffScreen
import com.example.ui.theme.BrushedSilver
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.DeepRoyalNavy
import com.example.ui.theme.ElectricRoyalBlue
import com.example.ui.theme.ElevatedSapphire
import com.example.ui.theme.IceCobalt
import com.example.ui.theme.MidnightObsidian
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.PlatinumWhite
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

const val ROUTE_BOOK = "book"
const val ROUTE_BOOKINGS = "bookings"
const val ROUTE_TARIFF = "tariff"
const val ROUTE_REFERRALS = "referrals"

private data class NavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val navTabs = listOf(
    NavTab(ROUTE_BOOK, "Book", Icons.Filled.DirectionsCar, Icons.Outlined.DirectionsCar),
    NavTab(ROUTE_BOOKINGS, "Bookings", Icons.AutoMirrored.Filled.ListAlt, Icons.AutoMirrored.Outlined.ListAlt),
    NavTab(ROUTE_TARIFF, "Tariff", Icons.Filled.PriceChange, Icons.Outlined.PriceChange),
    NavTab(ROUTE_REFERRALS, "Referrals", Icons.Filled.CardGiftcard, Icons.Outlined.CardGiftcard)
)

@Composable
fun DriveBeeAppContent() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    var currentUser by remember { mutableStateOf<FirebaseUser?>(Firebase.auth.currentUser) }
    var checkedAutoSignIn by remember { mutableStateOf(Firebase.auth.currentUser != null) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        if (!checkedAutoSignIn) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = {
                    currentUser = Firebase.auth.currentUser
                    checkedAutoSignIn = true
                },
                onUnauthenticated = {
                    checkedAutoSignIn = true
                },
                scope = scope
            )
        }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(
            onAuthSuccess = { currentUser = Firebase.auth.currentUser }
        )
    } else {
        val uid = user.uid
        key(uid) {
            val viewModel: MainViewModel = viewModel(
                key = uid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY]) {
                            "APPLICATION_KEY missing from CreationExtras"
                        }
                        val databaseId = app.getString(R.string.firestore_database_id)
                        val db = FirebaseFirestore.getInstance(databaseId)
                        MainViewModel(
                            repository = DriveBeeRepository(db),
                            nominatimRepository = NominatimRepository(),
                            currentUserId = uid
                        )
                    }
                }
            )
            AuthenticatedDriveBeeShell(
                firebaseUser = user,
                viewModel = viewModel,
                onSignOut = {
                    signOut(credentialManager, scope) {
                        currentUser = null
                    }
                }
            )
        }
    }
}

@Composable
private fun AuthenticatedDriveBeeShell(
    firebaseUser: FirebaseUser,
    viewModel: MainViewModel,
    onSignOut: () -> Unit
) {
    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val tariffsState by viewModel.tariffsState.collectAsStateWithLifecycle()
    val bookingsState by viewModel.bookingsState.collectAsStateWithLifecycle()
    val referralsState by viewModel.referralsState.collectAsStateWithLifecycle()
    val dispatchSettingsState by viewModel.dispatchSettingsState.collectAsStateWithLifecycle()
    val referralSummary by viewModel.referralSummary.collectAsStateWithLifecycle()
    val draft by viewModel.bookingDraft.collectAsStateWithLifecycle()
    val fareBreakdown by viewModel.liveFareBreakdown.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
    val actionMessage by viewModel.actionMessage.collectAsStateWithLifecycle()
    val confirmedBookingSheet by viewModel.confirmedBookingSheet.collectAsStateWithLifecycle()
    val mapSearchResults by viewModel.mapSearchResults.collectAsStateWithLifecycle()
    val isSearchingMap by viewModel.isSearchingMap.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    var showProfileDialog by remember { mutableStateOf(false) }

    LaunchedEffect(actionMessage) {
        actionMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearActionMessage()
        }
    }

    when (val pState = profileState) {
        is UiState.Loading -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MidnightObsidian),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = IceCobalt)
                    Spacer(Modifier.height(12.dp))
                    Text("Loading Drive Bee Taxi...", color = BrushedSilver)
                }
            }
        }
        is UiState.Error -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MidnightObsidian)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = pState.message,
                        color = CrimsonError,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(Modifier.height(16.dp))
                    Button(onClick = onSignOut) { Text("Sign Out") }
                }
            }
        }
        is UiState.Success -> {
            val profile = pState.data
            if (profile == null) {
                RegistrationScreen(
                    defaultName = firebaseUser.displayName.orEmpty(),
                    email = firebaseUser.email.orEmpty(),
                    isBusy = isBusy,
                    onRegister = { fullName, mobile, city, friendCode ->
                        viewModel.registerCustomer(
                            fullName = fullName,
                            mobile = mobile,
                            email = firebaseUser.email.orEmpty(),
                            city = city,
                            friendCode = friendCode
                        )
                    },
                    onSignOutClick = onSignOut
                )
            } else {
                val navController = rememberNavController()
                val backStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = backStackEntry?.destination?.route ?: ROUTE_BOOK

                val tariffsMap = (tariffsState as? UiState.Success)?.data.orEmpty()
                val dispatchSettings = (dispatchSettingsState as? UiState.Success)?.data

                val navigateToTab: (String) -> Unit = { route ->
                    navController.navigate(route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }

                BoxWithConstraints(modifier = Modifier.fillMaxSize().background(MidnightObsidian)) {
                    val useRail = maxWidth >= 700.dp

                    Scaffold(
                        containerColor = MidnightObsidian,
                        contentWindowInsets = WindowInsets.safeDrawing,
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        bottomBar = {
                            if (!useRail) {
                                NavigationBar(
                                    containerColor = DeepRoyalNavy,
                                    modifier = Modifier.navigationBarsPadding()
                                ) {
                                    navTabs.forEach { tab ->
                                        val selected = currentRoute == tab.route
                                        NavigationBarItem(
                                            selected = selected,
                                            onClick = { navigateToTab(tab.route) },
                                            icon = {
                                                Icon(
                                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                    contentDescription = tab.label
                                                )
                                            },
                                            label = { Text(tab.label) },
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = PlatinumWhite,
                                                selectedTextColor = IceCobalt,
                                                indicatorColor = ElectricRoyalBlue,
                                                unselectedIconColor = MutedSilver,
                                                unselectedTextColor = MutedSilver
                                            ),
                                            modifier = Modifier.testTag("nav_${tab.route}")
                                        )
                                    }
                                }
                            }
                        }
                    ) { innerPadding ->
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            if (useRail) {
                                NavigationRail(
                                    containerColor = DeepRoyalNavy,
                                    modifier = Modifier.fillMaxHeight()
                                ) {
                                    navTabs.forEach { tab ->
                                        val selected = currentRoute == tab.route
                                        NavigationRailItem(
                                            selected = selected,
                                            onClick = { navigateToTab(tab.route) },
                                            icon = {
                                                Icon(
                                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                    contentDescription = tab.label
                                                )
                                            },
                                            label = { Text(tab.label) }
                                        )
                                    }
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                                contentAlignment = Alignment.TopCenter
                            ) {
                                NavHost(
                                    navController = navController,
                                    startDestination = ROUTE_BOOK,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .widthIn(max = 760.dp)
                                ) {
                                    composable(ROUTE_BOOK) {
                                        BookingScreen(
                                            profile = profile,
                                            draft = draft,
                                            tariffs = tariffsMap,
                                            fareBreakdown = fareBreakdown,
                                            dispatchSettings = dispatchSettings,
                                            mapSearchResults = mapSearchResults,
                                            isSearchingMap = isSearchingMap,
                                            isBusy = isBusy,
                                            onTripTypeChange = viewModel::setTripType,
                                            onVehicleChange = viewModel::setVehicleCategory,
                                            onSwapLocations = viewModel::swapLocations,
                                            onSelectPlace = { place, isPickup ->
                                                if (isPickup) viewModel.setPickupPlace(place)
                                                else viewModel.setDropPlace(place)
                                            },
                                            onSearchMapPlaces = viewModel::searchPlaces,
                                            onTapMapCoordinates = viewModel::pickCoordinatesOnMap,
                                            onDistanceChange = viewModel::setDistanceInput,
                                            onApplySuggestedDistance = viewModel::applySuggestedMapDistance,
                                            onDateSelected = viewModel::setPickupDate,
                                            onTimeSelected = viewModel::setPickupTime,
                                            onReferralOptionChange = viewModel::setReferralOption,
                                            onFriendCodeChange = viewModel::setFriendCodeInput,
                                            onVerifyFriendCode = {
                                                viewModel.verifyFriendReferralCode(profile.referralCode)
                                            },
                                            onNavigateToTariff = { navigateToTab(ROUTE_TARIFF) },
                                            onSubmitBooking = { viewModel.submitBooking(profile) },
                                            onOpenProfileDialog = { showProfileDialog = true }
                                        )
                                    }
                                    composable(ROUTE_BOOKINGS) {
                                        MyBookingsScreen(
                                            bookingsState = bookingsState,
                                            dispatchSettings = dispatchSettings,
                                            onConfirmChannel = viewModel::confirmBookingChannel,
                                            onAssignDriver = viewModel::assignDriver,
                                            onVerifyAndComplete = viewModel::verifyAndCompleteTrip,
                                            onCancelBooking = viewModel::cancelBooking,
                                            onGoToBookTab = { navigateToTab(ROUTE_BOOK) }
                                        )
                                    }
                                    composable(ROUTE_TARIFF) {
                                        TariffScreen(
                                            tariffsState = tariffsState,
                                            dispatchSettings = dispatchSettings,
                                            onSaveTariff = viewModel::saveTariff,
                                            onSaveDispatchSettings = viewModel::saveDispatchSettings
                                        )
                                    }
                                    composable(ROUTE_REFERRALS) {
                                        ReferralsScreen(
                                            profile = profile,
                                            summary = referralSummary,
                                            referralsState = referralsState
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                confirmedBookingSheet?.let { booking ->
                    BookingConfirmationDialog(
                        booking = booking,
                        dispatchSettings = dispatchSettings,
                        onConfirmChannel = viewModel::confirmBookingChannel,
                        onDismiss = viewModel::dismissBookingSheet
                    )
                }

                if (showProfileDialog) {
                    CustomerProfileDialog(
                        profile = profile,
                        onDismiss = { showProfileDialog = false },
                        onSave = { name, mobile, city ->
                            viewModel.updateCustomerProfile(name, mobile, city)
                            showProfileDialog = false
                        },
                        onSignOut = {
                            showProfileDialog = false
                            onSignOut()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun CustomerProfileDialog(
    profile: CustomerProfile,
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit,
    onSignOut: () -> Unit
) {
    var name by remember { mutableStateOf(profile.fullName) }
    var mobile by remember { mutableStateOf(profile.mobileNumber) }
    var city by remember { mutableStateOf(profile.city) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DeepRoyalNavy,
        title = { Text("Customer Profile", color = PlatinumWhite) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Full Name") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = mobile,
                    onValueChange = { mobile = it.filter(Char::isDigit).take(10) },
                    label = { Text("Mobile Number") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true
                )
                OutlinedTextField(
                    value = city,
                    onValueChange = { city = it },
                    label = { Text("Tamil Nadu City") },
                    singleLine = true
                )
                Text(
                    text = "Referral Code: ${profile.referralCode}",
                    style = MaterialTheme.typography.labelLarge,
                    color = IceCobalt,
                    fontWeight = FontWeight.Bold
                )
                OutlinedButton(
                    onClick = onSignOut,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("sign_out_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = CrimsonError)
                    Text("  Sign Out", color = CrimsonError)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, mobile, city) },
                colors = ButtonDefaults.buttonColors(containerColor = ElectricRoyalBlue)
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}
