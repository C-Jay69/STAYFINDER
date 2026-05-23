package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.AccommodationType
import com.example.model.Listing
import com.example.model.RentalMode
import com.example.ui.components.DisclaimerDialog
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState

private fun getSafeMarkerIcon(hue: Float): com.google.android.gms.maps.model.BitmapDescriptor? {
    return try {
        BitmapDescriptorFactory.defaultMarker(hue)
    } catch (e: Throwable) {
         null
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(
    viewModel: ListingsViewModel,
    onNavigateToFilters: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToDetail: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val listings by viewModel.filteredListings.collectAsState()
    val rentalMode by viewModel.rentalMode.collectAsState()
    val currentCity by viewModel.currentLocationName.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var showSuggestions by remember { mutableStateOf(false) }
    var selectedListingForSheet by remember { mutableStateOf<Listing?>(null) }
    var showDisclaimer by remember { mutableStateOf(false) }

    val context = LocalContext.current

    // Set camera position dynamically as city centers modify
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(LatLng(37.7749, -122.4194), 12.5f)
    }

    LaunchedEffect(currentCity) {
        val coords = com.example.data.scraping.MockGeocoder.getCoords(currentCity)
        cameraPositionState.position = CameraPosition.fromLatLngZoom(LatLng(coords.first, coords.second), 12.2f)
    }

    // Typical Cities list simulation to acts as Google Places Autocomplete dropdown securely
    val suggestions = listOf("San Francisco", "New York", "London", "Tokyo", "Paris", "Chicago", "Miami", "Los Angeles")
        .filter { it.contains(searchQuery, ignoreCase = true) && searchQuery.isNotEmpty() && it != currentCity }

    Box(modifier = modifier.fillMaxSize().navigationBarsPadding()) {
        // Core Google Map component integration
        GoogleMap(
            modifier = Modifier.fillMaxSize().testTag("google_map_container"),
            cameraPositionState = cameraPositionState,
            onMapClick = { selectedListingForSheet = null }
        ) {
            listings.forEach { listing ->
                val markerColorHue = if (listing.type == AccommodationType.SHORT_TERM) {
                    120f // Standard HUE_GREEN without triggering static field classloading
                } else {
                    240f // Standard HUE_BLUE without triggering static field classloading
                }

                Marker(
                    state = MarkerState(position = LatLng(listing.lat, listing.lng)),
                    title = "Price: $${listing.price.toInt()}",
                    snippet = listing.title,
                    icon = getSafeMarkerIcon(markerColorHue),
                    onClick = {
                        selectedListingForSheet = listing
                        true
                    }
                )
            }
        }

        // Top Search Section (Search autocompleting, filter trigger, settings trigger, mode chip row)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(16.dp)
                .align(Alignment.TopCenter),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Autocomplete Search Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = {
                        searchQuery = it
                        showSuggestions = true
                    },
                    placeholder = { Text("Search location (e.g. London, Paris)") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search input magnify",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = Color.Transparent
                    ),
                    shape = RoundedCornerShape(24.dp),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("places_autocomplete_search_input")
                )

                Spacer(modifier = Modifier.width(8.dp))

                // Filters Scaffold Button
                Card(
                    onClick = onNavigateToFilters,
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("on_navigate_to_filters_button")
                ) {
                    Box(
                        modifier = Modifier.fillMaxHeight().padding(horizontal = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Filters",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = 12.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                // Settings Screen Button
                IconButton(
                    onClick = onNavigateToSettings,
                    modifier = Modifier
                        .size(48.dp)
                        .background(MaterialTheme.colorScheme.surface, CircleShape)
                        .testTag("on_navigate_to_settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Trigger settings panel",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(modifier = Modifier.width(6.dp))

                // Info Disclaimer Button
                IconButton(
                    onClick = { showDisclaimer = true },
                    modifier = Modifier
                        .size(48.dp)
                        .background(MaterialTheme.colorScheme.surface, CircleShape)
                        .testTag("disclaimer_info_trigger_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Disclaimer modal trigger",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Interactive Autocomplete Suggestions list
            if (showSuggestions && suggestions.isNotEmpty()) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("places_autocomplete_suggestions_panel"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(8.dp)
                ) {
                    Column(modifier = Modifier.padding(vertical = 8.dp)) {
                        suggestions.forEach { place ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        searchQuery = place
                                        showSuggestions = false
                                        viewModel.triggerSearch(place)
                                    }
                                    .padding(horizontal = 16.dp, vertical = 12.dp)
                                    .testTag("suggest_city_$place"),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = "Place Pin Icon",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = place,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            // Rental Classifications Slider Chip row
            LazyRow(
                modifier = Modifier.fillMaxWidth().testTag("rental_mode_chip_row"),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = rentalMode == RentalMode.BOTH,
                        onClick = { viewModel.updateRentalMode(RentalMode.BOTH) },
                        label = { Text("Display All") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    )
                }
                item {
                    FilterChip(
                        selected = rentalMode == RentalMode.SHORT_TERM,
                        onClick = { viewModel.updateRentalMode(RentalMode.SHORT_TERM) },
                        label = { Text("Holiday (Short)") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    )
                }
                item {
                    FilterChip(
                        selected = rentalMode == RentalMode.LONG_TERM,
                        onClick = { viewModel.updateRentalMode(RentalMode.LONG_TERM) },
                        label = { Text("Local Long-Term") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    )
                }
            }

            // Online / Offline Cache Indicator banner
            if (uiState is ListingsUiState.Success && (uiState as ListingsUiState.Success).isCachedOnly) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("offline_cached_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Cache info icon",
                            tint = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Connection Offline: Showing cached results",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }
        }

        // Live Loading indicator top progress bar
        if (uiState is ListingsUiState.Loading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier.padding(24.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        Text("Scraping properties...", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Manual Refresh Floating Action Button
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = if (selectedListingForSheet != null) 200.dp else 16.dp, end = 16.dp),
            contentAlignment = Alignment.BottomEnd
        ) {
            androidx.compose.material3.FloatingActionButton(
                onClick = { viewModel.triggerSearch(currentCity) },
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier
                    .size(56.dp)
                    .testTag("manual_refresh_fab")
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Manual aggregation refresh"
                )
            }
        }

        // Animated BottomSheet style details panel overlay
        AnimatedVisibility(
            visible = selectedListingForSheet != null,
            enter = slideInVertically(initialOffsetY = { it / 2 }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it / 2 }) + fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        ) {
            selectedListingForSheet?.let { listing ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("bottom_sheet_listing_preview"),
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // High Resolution Cover Image
                        AsyncImage(
                            model = listing.imageUrls.firstOrNull(),
                            contentDescription = "Listing Thumbnail photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(96.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.LightGray)
                        )

                        // Info Columns
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val labelText = if (listing.type == AccommodationType.SHORT_TERM) "Holiday" else "Monthly"
                                val labelColor = if (listing.type == AccommodationType.SHORT_TERM) Color(0xFF2E7D32) else Color(0xFF1565C0)
                                Text(
                                    text = labelText,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = labelColor
                                )
                                Text(
                                    text = "via ${listing.source}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = listing.title,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "$${listing.price.toInt()} / ${if (listing.type == AccommodationType.SHORT_TERM) "night" else "month"}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(
                                onClick = { onNavigateToDetail(listing.id) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(38.dp)
                                    .testTag("sheet_view_details_button"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary
                                ),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    "View Premium Details",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Active Legal Disclaimer Modal Popup
        if (showDisclaimer) {
            DisclaimerDialog(
                onDismiss = { showDisclaimer = false }
            )
        }
    }
}
