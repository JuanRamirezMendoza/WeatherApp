package com.example.weatherapp.presentation.home

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.weatherapp.R
import com.example.weatherapp.domain.model.Location
import com.example.weatherapp.ui.theme.AppBackground
import com.example.weatherapp.ui.theme.CardBackground
import com.example.weatherapp.ui.theme.OnCard
import com.example.weatherapp.ui.theme.WeatherAppTheme
import com.example.weatherapp.ui.theme.appButtonColors

// Conecta el ViewModel con la pantalla
@Composable
fun HomeRoute(
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LocationPermissionEffect(
        onResult = { viewModel.onIntent(HomeIntent.LocationPermissionResult(it)) }
    )
    HomeScreen(state = state, onIntent = viewModel::onIntent, modifier = modifier)
}

// Pide el permiso de ubicación una sola vez al abrir el Home
@Composable
private fun LocationPermissionEffect(onResult: (Boolean) -> Unit) {
    val context = LocalContext.current
    var alreadyAsked by rememberSaveable { mutableStateOf(false) }
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
        onResult
    )

    LaunchedEffect(Unit) {
        val permission = Manifest.permission.ACCESS_COARSE_LOCATION
        val isGranted = ContextCompat.checkSelfPermission(context, permission) ==
                PackageManager.PERMISSION_GRANTED

        if (isGranted) {
            onResult(true)
        } else if (!alreadyAsked) {
            alreadyAsked = true
            launcher.launch(permission)
        }
    }
}

// Usa la ubicación si hay permiso; si no, lo pide
@Composable
private fun rememberMyLocationAction(onIntent: (HomeIntent) -> Unit): () -> Unit {
    val context = LocalContext.current
    val permission = Manifest.permission.ACCESS_COARSE_LOCATION
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onIntent(HomeIntent.UseMyLocation)
        } else {
            Toast.makeText(context, R.string.location_permission_needed, Toast.LENGTH_LONG).show()
        }
    }

    return {
        val isGranted = ContextCompat.checkSelfPermission(context, permission) ==
                PackageManager.PERMISSION_GRANTED

        if (isGranted) onIntent(HomeIntent.UseMyLocation) else launcher.launch(permission)
    }
}

// Sin ViewModel: se puede previsualizar y probar
@Composable
fun HomeScreen(
    state: HomeUiState,
    onIntent: (HomeIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    val useMyLocation = rememberMyLocationAction(onIntent)
    var isSearchFocused by remember { mutableStateOf(false) }
    val showHistory = isSearchFocused && state.query.isBlank() && state.recentLocations.isNotEmpty()

    // Con la búsqueda abierta, "atrás" la cierra en vez de salir de la app
    BackHandler(enabled = state.query.isNotEmpty() || showHistory) {
        focusManager.clearFocus()
        onIntent(HomeIntent.QueryChanged(""))
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SearchField(
            query = state.query,
            modifier = Modifier.onFocusChanged { isSearchFocused = it.hasFocus },
            onQueryChange = { onIntent(HomeIntent.QueryChanged(it)) },
            onMyLocation = {
                focusManager.clearFocus()
                useMyLocation()
            }
        )

        val onSelect: (Location) -> Unit = { location ->
            focusManager.clearFocus()
            onIntent(HomeIntent.LocationSelected(location))
        }

        if (state.query.isNotBlank()) {
            SearchResults(
                state = state,
                onSelect = onSelect,
                onRetry = { onIntent(HomeIntent.RetrySearch) }
            )
        } else if (showHistory) {
            Text(stringResource(R.string.recent_searches))
            LocationList(state.recentLocations, onSelect)
        } else {
            ForecastSection(
                state = state,
                onRetry = { onIntent(HomeIntent.RetryForecast) },
                onRetryLocation = { onIntent(HomeIntent.RetryLocation) },
                onDaySelected = { onIntent(HomeIntent.DaySelected(it)) }
            )
        }
    }
}

@Composable
private fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    onMyLocation: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        shadowElevation = 2.dp
    ) {
        TextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(stringResource(R.string.search_location)) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(Icons.Default.Close, stringResource(R.string.delete_search))
                    }
                } else {
                    IconButton(onClick = onMyLocation) {
                        Icon(Icons.Default.LocationOn, stringResource(R.string.my_location))
                    }
                }
            },
            singleLine = true,
            // Sin la línea inferior que trae TextField por defecto
            colors = TextFieldDefaults.colors(
                focusedContainerColor = CardBackground,
                unfocusedContainerColor = CardBackground,
                focusedTextColor = OnCard,
                unfocusedTextColor = OnCard,
                focusedPlaceholderColor = OnCard,
                unfocusedPlaceholderColor = OnCard,
                focusedLeadingIconColor = OnCard,
                unfocusedLeadingIconColor = OnCard,
                focusedTrailingIconColor = OnCard,
                unfocusedTrailingIconColor = OnCard,
                cursorColor = AppBackground,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent
            )
        )
    }
}

@Composable
private fun SearchResults(
    state: HomeUiState,
    onSelect: (Location) -> Unit,
    onRetry: () -> Unit
) {
    when {
        state.isSearching -> Loading()
        state.searchError != null -> ErrorMessage(state.searchError, onRetry)
        state.hasNoResults -> Message(stringResource(R.string.no_location_founded))
        state.searchResults.isEmpty() -> Message(stringResource(R.string.two_letters_at_least))
        else -> LocationList(state.searchResults, onSelect)
    }
}

@Composable
private fun LocationList(locations: List<Location>, onSelect: (Location) -> Unit) {
    LazyColumn {
        items(locations, key = { it.id }) { location ->
            ListItem(
                headlineContent = { Text(location.name) },
                supportingContent = { Text(location.country) },
                modifier = Modifier.clickable { onSelect(location) },
                colors = ListItemDefaults.colors(
                    containerColor = CardBackground,
                    headlineColor = OnCard,
                    supportingColor = OnCard
                )
            )
        }
    }
}

@Composable
private fun ForecastSection(
    state: HomeUiState,
    onRetry: () -> Unit,
    onRetryLocation: () -> Unit,
    onDaySelected: (Int) -> Unit
) {
    when {
        state.isLoadingForecast -> Loading()
        state.forecastError != null -> ErrorMessage(state.forecastError, onRetry)
        state.forecast != null -> ForecastContent(
            forecast = state.forecast,
            selectedDayIndex = state.selectedDayIndex,
            onDaySelected = onDaySelected,
            modifier = Modifier.verticalScroll(rememberScrollState())
        )
        state.locationIssue == LocationIssue.PermissionDenied ->
            Message(stringResource(R.string.no_location_permission_search_a_city))
        state.locationIssue == LocationIssue.Unavailable -> Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Message(stringResource(R.string.check_if_GPS_on))
            Button(onClick = onRetryLocation, colors = appButtonColors()) { Text(stringResource(R.string.try_again)) }
        }
        else -> Message(stringResource(R.string.search_location_to_see_his_weather))
    }
}

@Composable
private fun Loading() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator(color = CardBackground)
    }
}

@Composable
fun Message(text: String) {
    Text(
        text = text,
        modifier = Modifier.fillMaxWidth(),
        textAlign = TextAlign.Center
    )
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    WeatherAppTheme {
        HomeScreen(state = HomeUiState(), onIntent = {})
    }
}