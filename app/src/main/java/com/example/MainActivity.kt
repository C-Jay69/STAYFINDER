package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.ui.DetailScreen
import com.example.ui.FiltersScreen
import com.example.ui.SettingsScreen
import com.example.ui.ListingsViewModel
import com.example.ui.MapScreen
import com.example.ui.theme.MyApplicationTheme

sealed interface Screen {
    object Map : Screen
    object Filters : Screen
    object Settings : Screen
    data class Detail(val listingId: String) : Screen
}

class MainActivity : ComponentActivity() {
    private val listingsViewModel: ListingsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                AppNavigator(viewModel = listingsViewModel)
            }
        }
    }
}

@Composable
fun AppNavigator(
    viewModel: ListingsViewModel,
    modifier: Modifier = Modifier
) {
    var currentScreen by remember { mutableStateOf<Screen>(Screen.Map) }

    BoxNavigator(
        currentScreen = currentScreen,
        onNavigate = { currentScreen = it },
        viewModel = viewModel,
        modifier = modifier
    )
}

@Composable
fun BoxNavigator(
    currentScreen: Screen,
    onNavigate: (Screen) -> Unit,
    viewModel: ListingsViewModel,
    modifier: Modifier = Modifier
) {
    when (currentScreen) {
        is Screen.Map -> {
            MapScreen(
                viewModel = viewModel,
                onNavigateToFilters = { onNavigate(Screen.Filters) },
                onNavigateToSettings = { onNavigate(Screen.Settings) },
                onNavigateToDetail = { id -> onNavigate(Screen.Detail(id)) },
                modifier = modifier.fillMaxSize()
            )
        }
        is Screen.Filters -> {
            FiltersScreen(
                viewModel = viewModel,
                onBack = { onNavigate(Screen.Map) },
                modifier = modifier.fillMaxSize()
            )
        }
        is Screen.Settings -> {
            SettingsScreen(
                onBack = { onNavigate(Screen.Map) },
                modifier = modifier.fillMaxSize()
            )
        }
        is Screen.Detail -> {
            DetailScreen(
                listingId = currentScreen.listingId,
                viewModel = viewModel,
                onBack = { onNavigate(Screen.Map) },
                modifier = modifier.fillMaxSize()
            )
        }
    }
}
