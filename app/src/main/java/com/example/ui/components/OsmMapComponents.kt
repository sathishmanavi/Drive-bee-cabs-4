package com.example.ui.components

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Color as AndroidColor
import android.location.LocationManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.TripOrigin
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.model.TamilNaduLocations
import com.example.model.TamilNaduPlace
import com.example.ui.theme.BrushedSilver
import com.example.ui.theme.ChromeBorder
import com.example.ui.theme.DeepRoyalNavy
import com.example.ui.theme.ElectricRoyalBlue
import com.example.ui.theme.ElevatedSapphire
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.IceCobalt
import com.example.ui.theme.MidnightObsidian
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.PlatinumWhite
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline
import java.io.File
import java.util.Locale

private fun ensureOsmConfigured(context: Context) {
    val config = Configuration.getInstance()
    config.userAgentValue = context.packageName
    config.osmdroidBasePath = File(context.cacheDir, "osmdroid")
    config.osmdroidTileCache = File(context.cacheDir, "osmdroid/tiles")
}

@Composable
fun MiniRouteOsmPreview(
    pickup: TamilNaduPlace?,
    drop: TamilNaduPlace?,
    suggestedKm: Double?,
    onOpenFullMap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    remember { ensureOsmConfigured(context) }

    val mapView = remember {
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(false)
            isClickable = false
            controller.setZoom(11.5)
            controller.setCenter(GeoPoint(13.0827, 80.2707))
        }
    }

    DisposableEffect(lifecycleOwner, mapView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mapView.onDetach()
        }
    }

    LaunchedEffect(pickup, drop) {
        mapView.overlays.clear()
        val points = mutableListOf<GeoPoint>()
        if (pickup != null) {
            val pt = GeoPoint(pickup.lat, pickup.lng)
            points.add(pt)
            mapView.overlays.add(Marker(mapView).apply {
                position = pt
                title = "Pickup: ${pickup.name}"
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
            })
        }
        if (drop != null) {
            val pt = GeoPoint(drop.lat, drop.lng)
            points.add(pt)
            mapView.overlays.add(Marker(mapView).apply {
                position = pt
                title = "Drop: ${drop.name}"
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
            })
        }
        if (points.size == 2) {
            val line = Polyline().apply {
                setPoints(points)
                outlinePaint.color = AndroidColor.parseColor("#2563EB")
                outlinePaint.strokeWidth = 8f
            }
            mapView.overlays.add(0, line)
            val box = BoundingBox.fromGeoPointsSafe(points)
            mapView.post {
                try {
                    mapView.zoomToBoundingBox(box.increaseByScale(1.4f), true)
                } catch (_: Exception) {
                    mapView.controller.setCenter(points.first())
                }
            }
        } else if (points.size == 1) {
            mapView.controller.setCenter(points.first())
            mapView.controller.setZoom(13.0)
        }
        mapView.invalidate()
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(176.dp)
            .clip(RoundedCornerShape(18.dp))
            .border(1.dp, ChromeBorder, RoundedCornerShape(18.dp))
            .clickable(onClick = onOpenFullMap)
            .testTag("mini_osm_map_preview")
    ) {
        AndroidView(
            factory = { mapView },
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp)
                .background(MidnightObsidian.copy(alpha = 0.85f), RoundedCornerShape(10.dp))
                .border(1.dp, ChromeBorder, RoundedCornerShape(10.dp))
                .padding(horizontal = 10.dp, vertical = 5.dp)
        ) {
            Text(
                text = "OpenStreetMap • Tamil Nadu",
                style = MaterialTheme.typography.labelSmall,
                color = BrushedSilver
            )
        }
        Surface(
            color = ElectricRoyalBlue,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.LocationOn,
                    contentDescription = "Open interactive OpenStreetMap picker",
                    tint = PlatinumWhite,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (suggestedKm != null) {
                        "Pick on Map (~${String.format(Locale.US, "%.1f", suggestedKm)} km)"
                    } else {
                        "Pick on Map"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = PlatinumWhite,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@SuppressLint("MissingPermission")
@Composable
fun OsmMapPickerDialog(
    initialPickingPickup: Boolean,
    pickup: TamilNaduPlace?,
    drop: TamilNaduPlace?,
    searchResults: List<TamilNaduPlace>,
    isSearching: Boolean,
    onSearchQueryChange: (String) -> Unit,
    onSelectPlace: (TamilNaduPlace, Boolean) -> Unit,
    onTapMapCoordinates: (Double, Double, Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    remember { ensureOsmConfigured(context) }

    var pickingPickup by remember { mutableStateOf(initialPickingPickup) }
    var searchText by remember { mutableStateOf("") }
    var showHubList by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            val loc = lm?.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                ?: lm?.getLastKnownLocation(LocationManager.GPS_PROVIDER)
            if (loc != null) {
                onTapMapCoordinates(loc.latitude, loc.longitude, pickingPickup)
            }
        }
    }

    val mapView = remember {
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            controller.setZoom(11.5)
            val start = pickup ?: TamilNaduLocations.popularHubs.first()
            controller.setCenter(GeoPoint(start.lat, start.lng))
        }
    }

    DisposableEffect(lifecycleOwner, mapView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mapView.onDetach()
        }
    }

    LaunchedEffect(pickup, drop, pickingPickup) {
        mapView.overlays.clear()

        val eventsOverlay = MapEventsOverlay(object : MapEventsReceiver {
            override fun singleTapConfirmedHelper(p: GeoPoint?): Boolean {
                if (p != null) {
                    onTapMapCoordinates(p.latitude, p.longitude, pickingPickup)
                }
                return true
            }

            override fun longPressHelper(p: GeoPoint?): Boolean = false
        })
        mapView.overlays.add(eventsOverlay)

        val points = mutableListOf<GeoPoint>()
        if (pickup != null) {
            val pt = GeoPoint(pickup.lat, pickup.lng)
            points.add(pt)
            mapView.overlays.add(Marker(mapView).apply {
                position = pt
                title = "Pickup: ${pickup.name}"
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
            })
        }
        if (drop != null) {
            val pt = GeoPoint(drop.lat, drop.lng)
            points.add(pt)
            mapView.overlays.add(Marker(mapView).apply {
                position = pt
                title = "Drop: ${drop.name}"
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
            })
        }
        if (points.size == 2) {
            mapView.overlays.add(1, Polyline().apply {
                setPoints(points)
                outlinePaint.color = AndroidColor.parseColor("#2563EB")
                outlinePaint.strokeWidth = 9f
            })
        }
        mapView.invalidate()
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = MidnightObsidian,
            modifier = Modifier.fillMaxSize()
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DeepRoyalNavy)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Tamil Nadu OpenStreetMap",
                            style = MaterialTheme.typography.titleLarge,
                            color = PlatinumWhite
                        )
                        Text(
                            text = "Tap on map or search address (No API key needed)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedSilver
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_osm_picker_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Close map picker",
                            tint = BrushedSilver
                        )
                    }
                }

                // Pickup / Drop Mode Toggle
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DeepRoyalNavy)
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FilterChip(
                        selected = pickingPickup,
                        onClick = { pickingPickup = true },
                        label = { Text("Set Pickup Pin") },
                        leadingIcon = {
                            Icon(
                                Icons.Outlined.TripOrigin,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ElectricRoyalBlue,
                            selectedLabelColor = PlatinumWhite,
                            selectedLeadingIconColor = PlatinumWhite
                        ),
                        modifier = Modifier.weight(1f).testTag("mode_pickup_chip")
                    )
                    FilterChip(
                        selected = !pickingPickup,
                        onClick = { pickingPickup = false },
                        label = { Text("Set Drop Pin") },
                        leadingIcon = {
                            Icon(
                                Icons.Outlined.Flag,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldSuccess.copy(alpha = 0.25f),
                            selectedLabelColor = PlatinumWhite,
                            selectedLeadingIconColor = EmeraldSuccess
                        ),
                        modifier = Modifier.weight(1f).testTag("mode_drop_chip")
                    )
                }

                // Search bar + My Location
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = searchText,
                        onValueChange = {
                            searchText = it
                            showHubList = true
                            onSearchQueryChange(it)
                        },
                        placeholder = { Text("Search Chennai, Madurai, Coimbatore...") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        trailingIcon = {
                            if (isSearching) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            } else if (searchText.isNotEmpty()) {
                                IconButton(onClick = {
                                    searchText = ""
                                    showHubList = false
                                }) {
                                    Icon(Icons.Filled.Close, contentDescription = "Clear search")
                                }
                            }
                        },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = IceCobalt,
                            unfocusedBorderColor = ChromeBorder,
                            focusedContainerColor = ElevatedSapphire,
                            unfocusedContainerColor = ElevatedSapphire
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("osm_search_input")
                    )
                    Surface(
                        color = ElevatedSapphire,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .size(52.dp)
                            .border(1.dp, ChromeBorder, RoundedCornerShape(12.dp))
                            .clickable {
                                val granted = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                ) == PackageManager.PERMISSION_GRANTED
                                if (granted) {
                                    val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
                                    val loc = lm?.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                                        ?: lm?.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                                    if (loc != null) {
                                        onTapMapCoordinates(loc.latitude, loc.longitude, pickingPickup)
                                        mapView.controller.animateTo(GeoPoint(loc.latitude, loc.longitude))
                                    }
                                } else {
                                    permissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                                }
                            }
                            .testTag("my_location_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.MyLocation,
                                contentDescription = "Use current location",
                                tint = IceCobalt
                            )
                        }
                    }
                }

                // Quick TN Hubs strip
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(bottom = 8.dp)
                ) {
                    items(TamilNaduLocations.popularHubs.take(8)) { hub ->
                        Surface(
                            color = ElevatedSapphire,
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier
                                .border(1.dp, ChromeBorder, RoundedCornerShape(20.dp))
                                .clickable {
                                    onSelectPlace(hub, pickingPickup)
                                    mapView.controller.animateTo(GeoPoint(hub.lat, hub.lng))
                                    mapView.controller.setZoom(13.5)
                                    showHubList = false
                                }
                        ) {
                            Text(
                                text = hub.name,
                                style = MaterialTheme.typography.labelMedium,
                                color = BrushedSilver,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                }

                // Map or Search Results
                Box(modifier = Modifier.weight(1f)) {
                    AndroidView(
                        factory = { mapView },
                        modifier = Modifier.fillMaxSize()
                    )

                    if (showHubList && searchResults.isNotEmpty()) {
                        Surface(
                            color = DeepRoyalNavy.copy(alpha = 0.96f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .border(1.dp, ChromeBorder, RoundedCornerShape(16.dp))
                                .clip(RoundedCornerShape(16.dp))
                        ) {
                            LazyColumn(
                                modifier = Modifier.height(230.dp),
                                contentPadding = PaddingValues(8.dp)
                            ) {
                                items(searchResults) { place ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable {
                                                onSelectPlace(place, pickingPickup)
                                                mapView.controller.animateTo(GeoPoint(place.lat, place.lng))
                                                mapView.controller.setZoom(13.5)
                                                showHubList = false
                                            }
                                            .padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.LocationOn,
                                            contentDescription = null,
                                            tint = IceCobalt,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(10.dp))
                                        Column {
                                            Text(
                                                text = place.name,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = PlatinumWhite,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = place.address,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MutedSilver,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Bottom Summary Bar
                Surface(
                    color = DeepRoyalNavy,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, ChromeBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .background(IceCobalt, CircleShape)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Pickup: ${pickup?.name ?: "Tap map to pick"}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = PlatinumWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .background(EmeraldSuccess, CircleShape)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Drop: ${drop?.name ?: "Tap map to pick"}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = PlatinumWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = onDismiss,
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricRoyalBlue),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("confirm_map_locations_button")
                        ) {
                            Text("Confirm Map Locations", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}
