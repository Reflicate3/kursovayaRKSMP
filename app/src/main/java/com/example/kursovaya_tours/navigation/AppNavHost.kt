package com.example.kursovaya_tours.navigation

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.kursovaya_tours.di.AppContainer
import com.example.kursovaya_tours.ui.screens.auth.LoginScreen
import com.example.kursovaya_tours.ui.screens.auth.RegisterScreen
import com.example.kursovaya_tours.ui.screens.booking.BookingScreen
import com.example.kursovaya_tours.ui.screens.catalog.CatalogScreen
import com.example.kursovaya_tours.ui.screens.details.TourDetailsScreen
import com.example.kursovaya_tours.ui.screens.orders.MyOrdersScreen
import com.example.kursovaya_tours.ui.screens.settings.SettingsScreen
import com.example.kursovaya_tours.ui.viewmodel.BookedTourDetailsEvent
import com.example.kursovaya_tours.ui.viewmodel.BookedTourDetailsViewModel
import com.example.kursovaya_tours.ui.viewmodel.BookingEvent
import com.example.kursovaya_tours.ui.viewmodel.BookingViewModel
import com.example.kursovaya_tours.ui.viewmodel.CatalogViewModel
import com.example.kursovaya_tours.ui.viewmodel.LoginEvent
import com.example.kursovaya_tours.ui.viewmodel.LoginViewModel
import com.example.kursovaya_tours.ui.viewmodel.MyOrdersViewModel
import com.example.kursovaya_tours.ui.viewmodel.RegisterEvent
import com.example.kursovaya_tours.ui.viewmodel.RegisterViewModel
import com.example.kursovaya_tours.ui.viewmodel.SettingsEvent
import com.example.kursovaya_tours.ui.viewmodel.SettingsViewModel
import com.example.kursovaya_tours.ui.viewmodel.TourDetailsUiState
import com.example.kursovaya_tours.ui.viewmodel.TourDetailsViewModel

private const val BOOKING_SUCCESS_KEY = "booking_success_key"
private const val BOOKING_SUCCESS_MESSAGE = "\u0411\u0440\u043e\u043d\u0438\u0440\u043e\u0432\u0430\u043d\u0438\u0435 \u0443\u0441\u043f\u0435\u0448\u043d\u043e \u043e\u0444\u043e\u0440\u043c\u043b\u0435\u043d\u043e"
private const val BOOKING_CANCELED_KEY = "booking_canceled_key"

@Composable
fun AppNavHost(
    appContainer: AppContainer,
    startDestination: String
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(AppDestination.Login.route) {
            val viewModel: LoginViewModel = viewModel(factory = LoginViewModel.factory(appContainer))
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            LaunchedEffect(viewModel) {
                viewModel.events.collect { event ->
                    if (event is LoginEvent.NavigateToCatalog) {
                        navController.navigate(AppDestination.Catalog.route) {
                            popUpTo(AppDestination.Login.route) {
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                    }
                }
            }

            LoginScreen(
                uiState = uiState,
                onLoginChanged = viewModel::onLoginChanged,
                onPasswordChanged = viewModel::onPasswordChanged,
                onLoginClick = viewModel::login,
                onRegisterClick = {
                    navController.navigate(AppDestination.Register.route) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(AppDestination.Register.route) {
            val viewModel: RegisterViewModel = viewModel(factory = RegisterViewModel.factory(appContainer))
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            LaunchedEffect(viewModel) {
                viewModel.events.collect { event ->
                    if (event is RegisterEvent.NavigateToLogin) {
                        navController.popBackStack()
                    }
                }
            }

            RegisterScreen(
                uiState = uiState,
                onNameChanged = viewModel::onNameChanged,
                onEmailChanged = viewModel::onEmailChanged,
                onPasswordChanged = viewModel::onPasswordChanged,
                onRepeatPasswordChanged = viewModel::onRepeatPasswordChanged,
                onRegisterClick = viewModel::register,
                onBackToLoginClick = { navController.popBackStack() }
            )
        }

        composable(AppDestination.Catalog.route) { backStackEntry ->
            val viewModel: CatalogViewModel = viewModel(factory = CatalogViewModel.factory(appContainer))
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val snackbarHostState = remember { SnackbarHostState() }

            LaunchedEffect(backStackEntry) {
                backStackEntry.savedStateHandle
                    .getStateFlow<String?>(BOOKING_SUCCESS_KEY, null)
                    .collect { message ->
                        if (!message.isNullOrBlank()) {
                            snackbarHostState.showSnackbar(message)
                            backStackEntry.savedStateHandle[BOOKING_SUCCESS_KEY] = null
                        }
                    }
            }

            CatalogScreen(
                uiState = uiState,
                onQueryChanged = viewModel::onQueryChange,
                onSearch = viewModel::search,
                onClearQuery = viewModel::clearQueryAndSearch,
                onResultItemClick = viewModel::rememberResultItem,
                onHistoryItemClick = viewModel::applyHistoryQuery,
                onClearHistoryClick = viewModel::clearHistory,
                onTourClick = { tourId ->
                    navController.navigate(AppDestination.TourDetails.createRoute(tourId)) {
                        launchSingleTop = true
                    }
                },
                onOrdersClick = {
                    navController.navigate(AppDestination.MyOrders.route) {
                        launchSingleTop = true
                    }
                },
                onSettingsClick = {
                    navController.navigate(AppDestination.Settings.route) {
                        launchSingleTop = true
                    }
                },
                onRefreshClick = viewModel::retryLastSearch,
                snackbarHostState = snackbarHostState
            )
        }

        composable(
            route = AppDestination.TourDetails.route,
            arguments = AppDestination.TourDetails.arguments
        ) { backStackEntry ->
            val tourId = checkNotNull(
                backStackEntry.arguments?.getString(AppDestination.TourDetails.ARG_TOUR_ID)
            )
            val viewModel: TourDetailsViewModel = viewModel(
                key = "tour_details_$tourId",
                factory = TourDetailsViewModel.factory(appContainer, tourId)
            )
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            TourDetailsScreen(
                uiState = uiState,
                onBackClick = { navController.popBackStack() },
                onBookClick = { id ->
                    navController.navigate(AppDestination.Booking.createRoute(id))
                },
                onRefreshClick = viewModel::refresh,
                isBooked = false
            )
        }

        composable(
            route = AppDestination.BookedTourDetails.route,
            arguments = AppDestination.BookedTourDetails.arguments
        ) { backStackEntry ->
            val tourId = checkNotNull(
                backStackEntry.arguments?.getString(AppDestination.BookedTourDetails.ARG_TOUR_ID)
            )
            val bookingId = checkNotNull(
                backStackEntry.arguments?.getString(AppDestination.BookedTourDetails.ARG_BOOKING_ID)
            )
            val viewModel: BookedTourDetailsViewModel = viewModel(
                key = "booked_tour_details_${tourId}_$bookingId",
                factory = BookedTourDetailsViewModel.factory(appContainer, tourId, bookingId)
            )
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            LaunchedEffect(viewModel) {
                viewModel.events.collect { event ->
                    if (event is BookedTourDetailsEvent.BookingCanceled) {
                        navController.getBackStackEntry(AppDestination.MyOrders.route)
                            .savedStateHandle[BOOKING_CANCELED_KEY] = true
                        navController.popBackStack()
                    }
                }
            }

            TourDetailsScreen(
                uiState = TourDetailsUiState(
                    isLoading = uiState.isLoading,
                    tour = uiState.tour,
                    errorMessage = uiState.errorMessage
                ),
                onBackClick = { navController.popBackStack() },
                onBookClick = {},
                onRefreshClick = viewModel::refresh,
                isBooked = true,
                isCancelLoading = uiState.isCancelling,
                cancelErrorMessage = uiState.cancelErrorMessage,
                onCancelBookingClick = viewModel::cancelBooking
            )
        }

        composable(
            route = AppDestination.Booking.route,
            arguments = AppDestination.Booking.arguments
        ) { backStackEntry ->
            val tourId = checkNotNull(
                backStackEntry.arguments?.getString(AppDestination.Booking.ARG_TOUR_ID)
            )
            val viewModel: BookingViewModel = viewModel(
                key = "booking_$tourId",
                factory = BookingViewModel.factory(appContainer, tourId)
            )
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            LaunchedEffect(viewModel) {
                viewModel.events.collect { event ->
                    if (event is BookingEvent.BookingCreated) {
                        navController.getBackStackEntry(AppDestination.Catalog.route)
                            .savedStateHandle[BOOKING_SUCCESS_KEY] = BOOKING_SUCCESS_MESSAGE
                        navController.navigate(AppDestination.Catalog.route) {
                            popUpTo(AppDestination.Catalog.route) {
                                inclusive = false
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                }
            }

            BookingScreen(
                uiState = uiState,
                onBackClick = { navController.popBackStack() },
                onDecreasePersonsClick = viewModel::decreasePersons,
                onIncreasePersonsClick = viewModel::increasePersons,
                onPhoneChanged = viewModel::onPhoneChanged,
                onSubmitClick = viewModel::submitBooking,
                onRefreshClick = viewModel::refreshTour
            )
        }

        composable(AppDestination.MyOrders.route) { backStackEntry ->
            val viewModel: MyOrdersViewModel = viewModel(factory = MyOrdersViewModel.factory(appContainer))
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            LaunchedEffect(backStackEntry) {
                backStackEntry.savedStateHandle
                    .getStateFlow(BOOKING_CANCELED_KEY, false)
                    .collect { bookingCanceled ->
                        if (bookingCanceled) {
                            viewModel.refresh()
                            backStackEntry.savedStateHandle[BOOKING_CANCELED_KEY] = false
                        }
                    }
            }

            MyOrdersScreen(
                uiState = uiState,
                onBackClick = { navController.popBackStack() },
                onRefreshClick = viewModel::refresh,
                onOpenTourClick = { tourId, bookingId ->
                    navController.navigate(AppDestination.BookedTourDetails.createRoute(tourId, bookingId)) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(AppDestination.Settings.route) {
            val viewModel: SettingsViewModel = viewModel(factory = SettingsViewModel.factory(appContainer))
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            LaunchedEffect(viewModel) {
                viewModel.events.collect { event ->
                    if (event is SettingsEvent.NavigateToLogin) {
                        navController.navigate(AppDestination.Login.route) {
                            popUpTo(navController.graph.id) {
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                    }
                }
            }

            SettingsScreen(
                uiState = uiState,
                onDarkThemeChecked = viewModel::onDarkThemeChecked,
                onLogoutClick = viewModel::logout,
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}
