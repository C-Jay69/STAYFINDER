package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.repository.ListingsRepository
import com.example.data.repository.ListingsRepositoryImpl
import com.example.data.scraping.AggregationManager
import com.example.model.AccommodationType
import com.example.model.FilterOptions
import com.example.model.Listing
import com.example.model.RentalMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.take

sealed interface ListingsUiState {
    object Loading : ListingsUiState
    data class Success(val listings: List<Listing>, val isCachedOnly: Boolean = false) : ListingsUiState
    data class Error(val message: String) : ListingsUiState
}

class ListingsViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val listingDao = db.listingDao()
    
    // Instantiate repository and aggregation manager
    private val repository: ListingsRepository = ListingsRepositoryImpl(listingDao)
    private val aggregationManager = AggregationManager(listingDao)

    private val _uiState = MutableStateFlow<ListingsUiState>(ListingsUiState.Loading)
    val uiState: StateFlow<ListingsUiState> = _uiState.asStateFlow()

    private val _currentLocationName = MutableStateFlow("San Francisco")
    val currentLocationName: StateFlow<String> = _currentLocationName.asStateFlow()

    private val _rentalMode = MutableStateFlow(RentalMode.BOTH)
    val rentalMode: StateFlow<RentalMode> = _rentalMode.asStateFlow()

    private val _filterOptions = MutableStateFlow(FilterOptions())
    val filterOptions: StateFlow<FilterOptions> = _filterOptions.asStateFlow()

    // Observe local Room cache Flow
    private val cachedListingsFlow = repository.getListingsFlow()

    // Combined Success state filtering applied locally
    val filteredListings: StateFlow<List<Listing>> = combine(
        cachedListingsFlow,
        _rentalMode,
        _filterOptions
    ) { listings, mode, filters ->
        listings.filter { listing ->
            // Filter by search query
            val matchesQuery = filters.searchQuery.isEmpty() || 
                listing.title.contains(filters.searchQuery, ignoreCase = true) ||
                listing.description.contains(filters.searchQuery, ignoreCase = true)

            // Filter by rental mode / type
            val matchesMode = when (mode) {
                RentalMode.SHORT_TERM -> listing.type == AccommodationType.SHORT_TERM
                RentalMode.LONG_TERM -> listing.type == AccommodationType.LONG_TERM
                RentalMode.BOTH -> true
            }

            // Filter of UI type explicitly
            val matchesType = filters.type == null || listing.type == filters.type

            // Price filtering
            val matchesMinPrice = filters.minPrice == null || listing.price >= filters.minPrice
            val matchesMaxPrice = filters.maxPrice == null || listing.price <= filters.maxPrice

            // Bedrooms filtering
            val matchesBedrooms = filters.bedrooms == null || listing.bedrooms >= filters.bedrooms

            // Sources filtering
            val matchesSource = filters.selectedSources.isEmpty() || filters.selectedSources.contains(listing.source)

            matchesQuery && matchesMode && matchesType && matchesMinPrice && matchesMaxPrice && matchesBedrooms && matchesSource
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        // Build initial scraping for default location
        triggerSearch("San Francisco")
    }

    fun triggerSearch(locationName: String) {
        _currentLocationName.value = locationName
        viewModelScope.launch {
            _uiState.value = ListingsUiState.Loading
            
            val context = getApplication<Application>().applicationContext
            val sharedPrefs = context.getSharedPreferences("StayFinderPrefs", android.content.Context.MODE_PRIVATE)
            val enabledAirbnb = sharedPrefs.getBoolean("SCRAPER_AIRBNB", true)
            val enabledBooking = sharedPrefs.getBoolean("SCRAPER_BOOKING", true)
            val enabledExpedia = sharedPrefs.getBoolean("SCRAPER_EXPEDIA", true)
            val enabledLocal = sharedPrefs.getBoolean("SCRAPER_LOCAL", true)

            // Perform parallel aggregation scrape from third-party simulated APIs
            val result = aggregationManager.aggregateAndCache(
                locationName,
                _rentalMode.value,
                enabledAirbnb = enabledAirbnb,
                enabledBooking = enabledBooking,
                enabledExpedia = enabledExpedia,
                enabledLocal = enabledLocal
            )
            
            result.fold(
                onSuccess = { listings ->
                    _uiState.value = ListingsUiState.Success(listings, isCachedOnly = false)
                },
                onFailure = { error ->
                    // Attempt to fallback to previously saved data in database
                    viewModelScope.launch {
                        try {
                            // Using take(1) to avoid infinite collect triggers on flow subscription
                            repository.getListingsFlow().take(1).collect { cached ->
                                if (cached.isNotEmpty()) {
                                    _uiState.value = ListingsUiState.Success(cached, isCachedOnly = true)
                                } else {
                                    _uiState.value = ListingsUiState.Error(error.localizedMessage ?: "Failed to aggregate listings.")
                                }
                            }
                        } catch (e: Exception) {
                            _uiState.value = ListingsUiState.Error(error.localizedMessage ?: "Failed to aggregate listings.")
                        }
                    }
                }
            )
        }
    }

    fun updateRentalMode(mode: RentalMode) {
        _rentalMode.value = mode
        // Refresh with new mode parameters
        triggerSearch(_currentLocationName.value)
    }

    fun updateFilters(newFilters: FilterOptions) {
        _filterOptions.value = newFilters
    }

    fun resetFilters() {
        _filterOptions.value = FilterOptions()
    }
}
