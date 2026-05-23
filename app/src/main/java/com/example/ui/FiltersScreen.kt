package com.example.ui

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AccommodationType
import com.example.model.FilterOptions
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FiltersScreen(
    viewModel: ListingsViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currentFilters by viewModel.filterOptions.collectAsState()

    // Temporary input page states
    var minPrice by remember(currentFilters) { mutableStateOf(currentFilters.minPrice ?: 0.0) }
    var maxPrice by remember(currentFilters) { mutableStateOf(currentFilters.maxPrice ?: 3000.0) }
    var bedrooms by remember(currentFilters) { mutableStateOf(currentFilters.bedrooms) }
    var selectedType by remember(currentFilters) { mutableStateOf(currentFilters.type) }
    var selectedSources by remember(currentFilters) { mutableStateOf(currentFilters.selectedSources) }

    var expandedDropdown by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.testTag("filters_screen_scaffold"),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Search Filters",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("filters_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close Filters button",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Accommodation Style Selector
            Column {
                Text(
                    text = "Stay Classification",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val classifications = listOf(
                        Pair("Short-Term Only", AccommodationType.SHORT_TERM),
                        Pair("Long-Term Monthly", AccommodationType.LONG_TERM)
                    )
                    classifications.forEach { (label, type) ->
                        val selected = selectedType == type
                        Card(
                            onClick = { selectedType = if (selected) null else type },
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp)
                                .testTag("class_chip_${type.name}"),
                            colors = CardDefaults.cardColors(
                                containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            border = if (selected) null else CardDefaults.outlinedCardBorder()
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                Text(
                                    text = label,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }
            }

            // Price Boundary Slider
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Price Parameters",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "$${minPrice.roundToInt()} - $${maxPrice.roundToInt()}+",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                RangeSlider(
                    value = minPrice.toFloat()..maxPrice.toFloat(),
                    onValueChange = { range ->
                        minPrice = range.start.toDouble()
                        maxPrice = range.endInclusive.toDouble()
                    },
                    valueRange = 0f..3000f,
                    steps = 30,
                    modifier = Modifier.testTag("price_range_slider"),
                    colors = SliderDefaults.colors(
                        thumbColor = MaterialTheme.colorScheme.primary,
                        activeTrackColor = MaterialTheme.colorScheme.primary
                    )
                )
            }

            // Bedrooms Selector (Interactive Dropdown Menu)
            Column {
                Text(
                    text = "Minimum Bedrooms Required",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(10.dp))
                
                ExposedDropdownMenuBox(
                    expanded = expandedDropdown,
                    onExpandedChange = { expandedDropdown = !expandedDropdown },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        readOnly = true,
                        value = when (bedrooms) {
                            null -> "Any Bedroom Count"
                            1 -> "1+ Bedroom"
                            else -> "$bedrooms+ Bedrooms"
                        },
                        onValueChange = {},
                        label = { Text("Select Bedrooms") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedDropdown) },
                        colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                            .testTag("bedrooms_dropdown_input")
                    )
                    ExposedDropdownMenu(
                        expanded = expandedDropdown,
                        onDismissRequest = { expandedDropdown = false }
                    ) {
                        listOf(null, 1, 2, 3, 4).forEach { count ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = when (count) {
                                            null -> "Any Bedroom Count"
                                            1 -> "1+ Bedroom"
                                            else -> "$count+ Bedrooms"
                                        }
                                    )
                                },
                                onClick = {
                                    bedrooms = count
                                    expandedDropdown = false
                                },
                                modifier = Modifier.testTag("bedrooms_option_${count ?: "any"}")
                            )
                        }
                    }
                }
            }

            // Search Source Filtering (Scraping Channels)
            Column {
                Text(
                    text = "Aggregated Platforms",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val availableSources = listOf("Airbnb", "Booking.com", "Expedia", "Local Broker")
                    availableSources.forEach { src ->
                        val contains = selectedSources.contains(src)
                        FilterChip(
                            selected = contains,
                            onClick = {
                                selectedSources = if (contains) {
                                    selectedSources - src
                                } else {
                                    selectedSources + src
                                }
                            },
                            label = { Text(src) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            modifier = Modifier.testTag("filter_chip_$src")
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Footer controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        minPrice = 0.0
                        maxPrice = 3000.0
                        bedrooms = null
                        selectedType = null
                        selectedSources = emptySet()
                        viewModel.resetFilters()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("filters_reset_button")
                ) {
                    Text("Reset")
                }

                Button(
                    onClick = {
                        val newOptions = FilterOptions(
                            minPrice = if (minPrice > 0) minPrice else null,
                            maxPrice = if (maxPrice < 3000) maxPrice else null,
                            type = selectedType,
                            bedrooms = bedrooms,
                            selectedSources = selectedSources
                        )
                        viewModel.updateFilters(newOptions)
                        onBack()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier
                        .weight(1.5f)
                        .height(50.dp)
                        .testTag("filters_apply_button")
                ) {
                    Text("Apply Filters", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
