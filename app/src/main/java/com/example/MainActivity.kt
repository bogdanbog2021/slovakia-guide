package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.GeoUtils
import com.example.data.PreferencesStore
import com.example.data.SlovakiaFirestoreRepository
import com.example.model.AppLanguage
import com.example.model.AppStrings
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.signOutFromApp
import com.example.ui.components.PlaceDetailSheet
import com.example.ui.screens.MapExploreScreen
import com.example.ui.screens.SavedPlacesScreen
import com.example.ui.screens.ToolsAndAdminScreen
import com.example.ui.screens.TripPlannerScreen
import com.example.ui.theme.SlovakiaGuideTheme
import com.example.viewmodel.SlovakiaViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

enum class MainDestination {
    MAP,
    TRIP,
    SAVED,
    TOOLS
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SlovakiaGuideAppRoot()
        }
    }
}

@Composable
private fun SlovakiaGuideAppRoot() {
    val context = LocalContext.current
    val prefsStore = remember(context) { PreferencesStore(context.applicationContext) }
    val prefs by prefsStore.preferencesFlow.collectAsStateWithLifecycle(
        initialValue = com.example.data.UserPreferences()
    )
    val scope = rememberCoroutineScope()

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    SlovakiaGuideTheme(darkTheme = prefs.darkTheme) {
        val user = currentUser
        if (user == null) {
            AuthScreen(
                language = prefs.language,
                onLanguageSelected = { lang -> scope.launch { prefsStore.setLanguage(lang) } },
                onAuthSuccess = { currentUser = Firebase.auth.currentUser }
            )
        } else {
            val uid = user.uid
            key(uid) {
                AuthenticatedSlovakiaShell(
                    currentUserId = uid,
                    userDisplayName = user.displayName,
                    userEmail = user.email,
                    onSignedOut = { currentUser = Firebase.auth.currentUser }
                )
            }
        }
    }
}

@Composable
private fun AuthenticatedSlovakiaShell(
    currentUserId: String,
    userDisplayName: String?,
    userEmail: String?,
    onSignedOut: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val snackbarHostState = remember { SnackbarHostState() }

    val vm: SlovakiaViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                SlovakiaViewModel(
                    repository = SlovakiaFirestoreRepository(db),
                    prefsStore = PreferencesStore(app.applicationContext),
                    currentUserId = currentUserId,
                    currentUserEmail = userEmail
                )
            }
        }
    )

    val uiState by vm.uiState.collectAsStateWithLifecycle()
    var currentTab by remember { mutableStateOf(MainDestination.MAP) }
    val lang = uiState.language

    // Back press on secondary tabs returns cleanly to Map
    if (currentTab != MainDestination.MAP) {
        BackHandler { currentTab = MainDestination.MAP }
    }

    // Surface status / error messages cleanly in Snackbar
    LaunchedEffect(uiState.statusMessage) {
        uiState.statusMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg, duration = SnackbarDuration.Short)
            vm.clearStatusMessage()
        }
    }
    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { err ->
            snackbarHostState.showSnackbar(err, duration = SnackbarDuration.Short)
            vm.clearErrorMessage()
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        val navItems = listOf(
            Triple(MainDestination.MAP, AppStrings.navMap(lang), Icons.Rounded.Map),
            Triple(MainDestination.TRIP, AppStrings.navPlanner(lang), Icons.Rounded.Route),
            Triple(MainDestination.SAVED, AppStrings.navSaved(lang), Icons.Rounded.Favorite),
            Triple(MainDestination.TOOLS, AppStrings.navTools(lang), Icons.Rounded.Tune)
        )

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 4.dp
                    ) {
                        navItems.forEach { (dest, label, icon) ->
                            val selected = currentTab == dest
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = dest },
                                icon = {
                                    BadgedBox(
                                        badge = {
                                            if (dest == MainDestination.TRIP && uiState.tripStops.isNotEmpty()) {
                                                Badge { Text(uiState.tripStops.size.toString()) }
                                            }
                                        }
                                    ) {
                                        Icon(icon, contentDescription = label)
                                    }
                                },
                                label = { Text(label) },
                                modifier = Modifier.testTag("nav_${dest.name.lowercase()}")
                            )
                        }
                    }
                }
            },
            contentWindowInsets = WindowInsets(0, 0, 0, 0)
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.statusBarsPadding()
                    ) {
                        navItems.forEach { (dest, label, icon) ->
                            NavigationRailItem(
                                selected = currentTab == dest,
                                onClick = { currentTab = dest },
                                icon = { Icon(icon, contentDescription = label) },
                                label = { Text(label) },
                                modifier = Modifier.testTag("nav_${dest.name.lowercase()}")
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    when (currentTab) {
                        MainDestination.MAP -> MapExploreScreen(
                            uiState = uiState,
                            onSearchQueryChange = vm::setSearchQuery,
                            onToggleCategory = vm::toggleCategory,
                            onToggleFavoritesFilter = vm::toggleFavoritesFilter,
                            onResetFilters = vm::resetFilters,
                            onSetMapLayer = vm::setMapLayer,
                            onSetSortMode = vm::setSortMode,
                            onViewportChanged = vm::updateViewport,
                            onSelectPlace = vm::selectPlace,
                            onFocusPlace = { vm.focusOnPlace(it, openCard = true) },
                            onUserLocationFound = { lat, lng -> vm.updateUserLocation(lat, lng, recenter = true) },
                            onLanguageCycle = {
                                val next = when (lang) {
                                    AppLanguage.RU -> AppLanguage.EN
                                    AppLanguage.EN -> AppLanguage.SK
                                    AppLanguage.SK -> AppLanguage.RU
                                }
                                vm.setLanguage(next)
                            }
                        )

                        MainDestination.TRIP -> TripPlannerScreen(
                            uiState = uiState,
                            onOptimizeOrder = vm::optimizeTripOrder,
                            onChangeStopDay = vm::updateTripStopDay,
                            onRemoveStop = vm::removeTripStop,
                            onSelectPlace = vm::selectPlace,
                            onGoToMap = { currentTab = MainDestination.MAP },
                            onExportFeedback = { fmt ->
                                scope.launch {
                                    snackbarHostState.showSnackbar(
                                        AppStrings.t(lang, "Экспорт $fmt готов", "$fmt export ready", "$fmt export pripravený")
                                    )
                                }
                            }
                        )

                        MainDestination.SAVED -> SavedPlacesScreen(
                            uiState = uiState,
                            onSelectPlace = vm::selectPlace,
                            onToggleFavorite = vm::toggleFavorite,
                            onGoToMap = { currentTab = MainDestination.MAP }
                        )

                        MainDestination.TOOLS -> ToolsAndAdminScreen(
                            uiState = uiState,
                            userDisplayName = userDisplayName,
                            userEmail = userEmail,
                            onSetLanguage = vm::setLanguage,
                            onSetDarkTheme = vm::setDarkTheme,
                            onImportPoints = vm::importPoints,
                            onSavePlace = vm::saveCustomOrAdminPlace,
                            onSignOut = {
                                signOutFromApp(
                                    credentialManager = credentialManager,
                                    scope = scope,
                                    onSignOutComplete = onSignedOut
                                )
                            }
                        )
                    }
                }
            }
        }

        // Rich Place Detail Bottom Sheet (Expandable Fullscreen)
        uiState.selectedPlace?.let { selected ->
            val nearby = remember(selected.id, uiState.allPlaces) {
                uiState.allPlaces
                    .asSequence()
                    .filter { it.id != selected.id }
                    .sortedBy { GeoUtils.haversineKm(selected.lat, selected.lng, it.lat, it.lng) }
                    .take(5)
                    .toList()
            }
            PlaceDetailSheet(
                place = selected,
                language = lang,
                isFavorite = selected.id in uiState.favoriteIds,
                isInTrip = selected.id in uiState.tripStopPlaceIds,
                userLocation = if (uiState.userLat != null && uiState.userLng != null) {
                    uiState.userLat!! to uiState.userLng!!
                } else null,
                nearbyPlaces = nearby,
                onDismiss = { vm.selectPlace(null) },
                onToggleFavorite = { vm.toggleFavorite(selected) },
                onToggleTrip = { vm.toggleTripStop(selected) },
                onSelectNearby = { near -> vm.focusOnPlace(near, openCard = true) }
            )
        }
    }
}
