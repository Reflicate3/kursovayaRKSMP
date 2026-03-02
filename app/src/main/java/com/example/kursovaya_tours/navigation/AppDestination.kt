package com.example.kursovaya_tours.navigation

import androidx.navigation.NavType
import androidx.navigation.navArgument

sealed class AppDestination(val route: String) {
    data object Login : AppDestination("login")
    data object Register : AppDestination("register")
    data object Catalog : AppDestination("catalog")
    data object MyOrders : AppDestination("my_orders")
    data object Settings : AppDestination("settings")

    data object TourDetails : AppDestination("tour_details/{tourId}") {
        const val ARG_TOUR_ID = "tourId"
        fun createRoute(tourId: String): String = "tour_details/$tourId"
        val arguments = listOf(
            navArgument(ARG_TOUR_ID) { type = NavType.StringType }
        )
    }

    data object Booking : AppDestination("booking/{tourId}") {
        const val ARG_TOUR_ID = "tourId"
        fun createRoute(tourId: String): String = "booking/$tourId"
        val arguments = listOf(
            navArgument(ARG_TOUR_ID) { type = NavType.StringType }
        )
    }

    data object BookedTourDetails : AppDestination("booked_tour_details/{tourId}/{bookingId}") {
        const val ARG_TOUR_ID = "tourId"
        const val ARG_BOOKING_ID = "bookingId"
        fun createRoute(tourId: String, bookingId: String): String = "booked_tour_details/$tourId/$bookingId"
        val arguments = listOf(
            navArgument(ARG_TOUR_ID) { type = NavType.StringType },
            navArgument(ARG_BOOKING_ID) { type = NavType.StringType }
        )
    }
}
