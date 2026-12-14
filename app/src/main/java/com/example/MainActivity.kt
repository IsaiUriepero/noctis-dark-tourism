package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Hotel
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.BookingRepository
import com.example.data.WishlistStore
import com.example.data.attemptAutoSignIn
import com.example.data.authStateFlow
import com.example.domain.ArchiveCatalog
import com.example.domain.BookingRecord
import com.example.ui.components.DigitalItineraryPassDialog
import com.example.ui.screens.BookingScreen
import com.example.ui.screens.DestinationDetailScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.ItineraryAuthGateScreen
import com.example.ui.screens.ItineraryScreen
import com.example.ui.screens.RoutesScreen
import com.example.ui.screens.SavedScreen
import com.example.ui.theme.LocalNoctisTokens
import com.example.ui.theme.NoctisArchiveTheme
import com.example.ui.viewmodel.ArchiveViewModel
import com.example.ui.viewmodel.BookingMutationState
import com.example.ui.viewmodel.BookingViewModel
import com.example.ui.viewmodel.CatalogMode
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

object AppRoutes {
    const val EXPLORE = "explore"
    const val ROUTES = "routes"
    const val SAVED = "saved"
    const val ITINERARY = "itinerary"
    const val DESTINATION_DETAIL = "destination/{slug}"
    const val BOOKING = "booking/{destinationId}?expeditionId={expeditionId}&hotelId={hotelId}"

    fun destination(slug: String) = "destination/$slug"
    fun booking(
        destinationId: String,
        expeditionId: String? = null,
        hotelId: String? = null,
    ): String {
        val params = buildList {
            if (expeditionId != null) add("expeditionId=$expeditionId")
            if (hotelId != null) add("hotelId=$hotelId")
        }
        return if (params.isEmpty()) {
            "booking/$destinationId"
        } else {
            "booking/$destinationId?${params.joinToString("&")}"
        }
    }
}

private enum class TopLevelTab(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
) {
    EXPLORE(
        route = AppRoutes.EXPLORE,
        labelRes = R.string.nav_explore,
        selectedIcon = Icons.Filled.Explore,
        unselectedIcon = Icons.Outlined.Explore,
        testTag = "nav_tab_explore",
    ),
    ROUTES(
        route = AppRoutes.ROUTES,
        labelRes = R.string.nav_routes,
        selectedIcon = Icons.Filled.Hotel,
        unselectedIcon = Icons.Outlined.Hotel,
        testTag = "nav_tab_routes",
    ),
    SAVED(
        route = AppRoutes.SAVED,
        labelRes = R.string.nav_saved,
        selectedIcon = Icons.Filled.Bookmark,
        unselectedIcon = Icons.Outlined.BookmarkBorder,
        testTag = "nav_tab_saved",
    ),
    ITINERARY(
        route = AppRoutes.ITINERARY,
        labelRes = R.string.nav_itinerary,
        selectedIcon = Icons.Filled.ConfirmationNumber,
        unselectedIcon = Icons.Outlined.ConfirmationNumber,
        testTag = "nav_tab_itinerary",
    ),
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NoctisArchiveApp()
        }
    }
}

@Composable
fun NoctisArchiveApp() {
    val archiveViewModel: ArchiveViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                ArchiveViewModel(WishlistStore(app))
            }
        }
    )
    val archiveState by archiveViewModel.uiState.collectAsStateWithLifecycle()

    val auth = remember { Firebase.auth }
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            scope = scope,
        )
    }

    NoctisArchiveTheme(atmosphere = archiveState.effectiveAtmosphere) {
        val tokens = LocalNoctisTokens.current
        val navController = rememberNavController()
        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = backStackEntry?.destination?.route

        val showTopLevelNav = currentRoute in listOf(
            AppRoutes.EXPLORE,
            AppRoutes.ROUTES,
            AppRoutes.SAVED,
            AppRoutes.ITINERARY,
        )

        val navigateTopLevel: (String) -> Unit = { targetRoute ->
            navController.navigate(targetRoute) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavRail = maxWidth >= 600.dp

            Scaffold(
                containerColor = tokens.surface,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                bottomBar = {
                    if (showTopLevelNav && !useNavRail) {
                        Surface(
                            color = tokens.surfaceElevated,
                            border = BorderStroke(1.dp, tokens.outlineHairline),
                        ) {
                            NavigationBar(
                                containerColor = tokens.surfaceElevated,
                                tonalElevation = 0.dp,
                            ) {
                                TopLevelTab.entries.forEach { tab ->
                                    val selected = currentRoute == tab.route
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { navigateTopLevel(tab.route) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = stringResource(tab.labelRes),
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = stringResource(tab.labelRes),
                                                style = MaterialTheme.typography.labelSmall,
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = tokens.onPrimary,
                                            selectedTextColor = tokens.primary,
                                            indicatorColor = tokens.primary,
                                            unselectedIconColor = tokens.onSurfaceMuted,
                                            unselectedTextColor = tokens.onSurfaceMuted,
                                        ),
                                        modifier = Modifier.testTag(tab.testTag),
                                    )
                                }
                            }
                        }
                    }
                },
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    if (showTopLevelNav && useNavRail) {
                        NavigationRail(
                            containerColor = tokens.surfaceElevated,
                            modifier = Modifier.fillMaxHeight(),
                        ) {
                            TopLevelTab.entries.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateTopLevel(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = stringResource(tab.labelRes),
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = stringResource(tab.labelRes),
                                            style = MaterialTheme.typography.labelSmall,
                                        )
                                    },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = tokens.onPrimary,
                                        selectedTextColor = tokens.primary,
                                        indicatorColor = tokens.primary,
                                        unselectedIconColor = tokens.onSurfaceMuted,
                                        unselectedTextColor = tokens.onSurfaceMuted,
                                    ),
                                    modifier = Modifier.testTag(tab.testTag),
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    ) {
                        NavHost(
                            navController = navController,
                            startDestination = AppRoutes.EXPLORE,
                        ) {
                            composable(AppRoutes.EXPLORE) {
                                ExploreScreen(
                                    uiState = archiveState,
                                    isSignedIn = currentUser != null,
                                    onSelectCategory = archiveViewModel::selectCategory,
                                    onSearchQueryChange = archiveViewModel::updateSearchQuery,
                                    onApplyFilters = archiveViewModel::applyFilters,
                                    onResetFilters = archiveViewModel::resetFilters,
                                    onToggleSave = { archiveViewModel.toggleSaved(it.id) },
                                    onInspectDestination = { dest ->
                                        navController.navigate(AppRoutes.destination(dest.slug))
                                    },
                                    onSeeCatalogClick = { navigateTopLevel(AppRoutes.ROUTES) },
                                    onSavedClick = { navigateTopLevel(AppRoutes.SAVED) },
                                    onAccountClick = { navigateTopLevel(AppRoutes.ITINERARY) },
                                    modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars),
                                )
                            }

                            composable(AppRoutes.ROUTES) {
                                RoutesScreen(
                                    uiState = archiveState,
                                    isSignedIn = currentUser != null,
                                    onSelectCategory = archiveViewModel::selectCategory,
                                    onSelectCatalogMode = archiveViewModel::selectCatalogMode,
                                    onToggleProtocolLevel = archiveViewModel::toggleProtocolLevelFilter,
                                    onInspectDestination = { dest ->
                                        navController.navigate(AppRoutes.destination(dest.slug))
                                    },
                                    onReserveExpedition = { dest, exp ->
                                        navController.navigate(AppRoutes.booking(dest.id, exp.id, null))
                                    },
                                    onReserveFromHotel = { dest ->
                                        archiveViewModel.selectCatalogMode(CatalogMode.HOTELS)
                                        navController.navigate(AppRoutes.booking(dest.id, null, dest.nearbyHotels.firstOrNull()?.id))
                                    },
                                    onSavedClick = { navigateTopLevel(AppRoutes.SAVED) },
                                    onAccountClick = { navigateTopLevel(AppRoutes.ITINERARY) },
                                    modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars),
                                )
                            }

                            composable(AppRoutes.SAVED) {
                                SavedScreen(
                                    uiState = archiveState,
                                    isSignedIn = currentUser != null,
                                    onToggleSave = { archiveViewModel.toggleSaved(it.id) },
                                    onInspectDestination = { dest ->
                                        navController.navigate(AppRoutes.destination(dest.slug))
                                    },
                                    onExploreClick = { navigateTopLevel(AppRoutes.EXPLORE) },
                                    onAccountClick = { navigateTopLevel(AppRoutes.ITINERARY) },
                                    modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars),
                                )
                            }

                            composable(AppRoutes.ITINERARY) {
                                val user = currentUser
                                if (user == null) {
                                    ItineraryAuthGateScreen(
                                        atmosphere = archiveState.effectiveAtmosphere,
                                        savedCount = archiveState.savedIds.size,
                                        onSavedClick = { navigateTopLevel(AppRoutes.SAVED) },
                                        onAuthSuccess = {},
                                        onAccountClick = {},
                                        modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars),
                                    )
                                } else {
                                    key(user.uid) {
                                        val bookingViewModel: BookingViewModel = viewModel(
                                            key = user.uid,
                                            factory = viewModelFactory {
                                                initializer {
                                                    val app = checkNotNull(this[APPLICATION_KEY])
                                                    val dbId = app.getString(R.string.firestore_database_id)
                                                    val db = FirebaseFirestore.getInstance(dbId)
                                                    BookingViewModel(BookingRepository(db), user.uid)
                                                }
                                            },
                                        )
                                        val bookingsState by bookingViewModel.bookingsState.collectAsStateWithLifecycle()
                                        val mutationState by bookingViewModel.mutationState.collectAsStateWithLifecycle()

                                        ItineraryScreen(
                                            user = user,
                                            atmosphere = archiveState.effectiveAtmosphere,
                                            savedCount = archiveState.savedIds.size,
                                            bookingsState = bookingsState,
                                            mutationState = mutationState,
                                            bookingViewModel = bookingViewModel,
                                            onExploreClick = { navigateTopLevel(AppRoutes.EXPLORE) },
                                            onSavedClick = { navigateTopLevel(AppRoutes.SAVED) },
                                            onAccountClick = {},
                                            modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars),
                                        )
                                    }
                                }
                            }

                            composable(
                                route = AppRoutes.DESTINATION_DETAIL,
                                arguments = listOf(navArgument("slug") { type = NavType.StringType }),
                            ) { entry ->
                                val slug = entry.arguments?.getString("slug").orEmpty()
                                val destination = ArchiveCatalog.findBySlug(slug) ?: ArchiveCatalog.destinations.first()
                                DestinationDetailScreen(
                                    destination = destination,
                                    isSaved = destination.id in archiveState.savedIds,
                                    onToggleSave = { archiveViewModel.toggleSaved(it.id) },
                                    onAtmosphereEnter = { archiveViewModel.setDetailAtmosphereOverride(it) },
                                    onAtmosphereExit = { archiveViewModel.setDetailAtmosphereOverride(null) },
                                    onBack = { navController.popBackStack() },
                                    onStartBooking = { dest, exp, hotelId ->
                                        navController.navigate(AppRoutes.booking(dest.id, exp?.id, hotelId))
                                    },
                                )
                            }

                            composable(
                                route = AppRoutes.BOOKING,
                                arguments = listOf(
                                    navArgument("destinationId") { type = NavType.StringType },
                                    navArgument("expeditionId") {
                                        type = NavType.StringType
                                        nullable = true
                                        defaultValue = null
                                    },
                                    navArgument("hotelId") {
                                        type = NavType.StringType
                                        nullable = true
                                        defaultValue = null
                                    },
                                ),
                            ) { entry ->
                                val destId = entry.arguments?.getString("destinationId").orEmpty()
                                val expId = entry.arguments?.getString("expeditionId")
                                val hotelId = entry.arguments?.getString("hotelId")
                                val destination = ArchiveCatalog.findById(destId) ?: ArchiveCatalog.destinations.first()

                                val user = currentUser
                                if (user == null) {
                                    BookingScreen(
                                        destination = destination,
                                        initialExpeditionId = expId,
                                        initialHotelId = hotelId,
                                        isSignedIn = false,
                                        mutationState = BookingMutationState.Idle,
                                        onAtmosphereEnter = { archiveViewModel.setDetailAtmosphereOverride(it) },
                                        onAtmosphereExit = { archiveViewModel.setDetailAtmosphereOverride(null) },
                                        onBack = { navController.popBackStack() },
                                        onConfirmBooking = { _, _, _, _, _, _ -> },
                                        onAuthSuccess = {},
                                    )
                                } else {
                                    key(user.uid) {
                                        val bookingViewModel: BookingViewModel = viewModel(
                                            key = user.uid,
                                            factory = viewModelFactory {
                                                initializer {
                                                    val app = checkNotNull(this[APPLICATION_KEY])
                                                    val dbId = app.getString(R.string.firestore_database_id)
                                                    val db = FirebaseFirestore.getInstance(dbId)
                                                    BookingViewModel(BookingRepository(db), user.uid)
                                                }
                                            },
                                        )
                                        val mutationState by bookingViewModel.mutationState.collectAsStateWithLifecycle()
                                        var confirmedPass by remember { mutableStateOf<BookingRecord?>(null) }

                                        confirmedPass?.let { createdRecord ->
                                            DigitalItineraryPassDialog(
                                                booking = createdRecord,
                                                onDismiss = {
                                                    confirmedPass = null
                                                    bookingViewModel.clearMutationState()
                                                    navigateTopLevel(AppRoutes.ITINERARY)
                                                },
                                                primaryCtaLabel = stringResource(R.string.booking_view_reservations_cta),
                                                onPrimaryCta = {
                                                    confirmedPass = null
                                                    bookingViewModel.clearMutationState()
                                                    navigateTopLevel(AppRoutes.ITINERARY)
                                                },
                                            )
                                        }

                                        BookingScreen(
                                            destination = destination,
                                            initialExpeditionId = expId,
                                            initialHotelId = hotelId,
                                            isSignedIn = true,
                                            mutationState = mutationState,
                                            onAtmosphereEnter = { archiveViewModel.setDetailAtmosphereOverride(it) },
                                            onAtmosphereExit = { archiveViewModel.setDetailAtmosphereOverride(null) },
                                            onBack = { navController.popBackStack() },
                                            onConfirmBooking = { selectedExpId, selectedHotelId, dateIso, guests, nights, notes ->
                                                val exp = destination.expeditions.first { it.id == selectedExpId }
                                                val hotel = destination.nearbyHotels.first { it.id == selectedHotelId }
                                                bookingViewModel.createBooking(
                                                    destination = destination,
                                                    expedition = exp,
                                                    hotel = hotel,
                                                    departureDateIso = dateIso,
                                                    guestsCount = guests,
                                                    nightsCount = nights,
                                                    specialNotes = notes,
                                                    onConfirmed = { createdRecord ->
                                                        confirmedPass = createdRecord
                                                    },
                                                )
                                            },
                                            onAuthSuccess = {},
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
