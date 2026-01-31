package com.example.eventbookingapp.fullcreativetask.ui

/**
 * Author: Raghavendra K
 * Updated on: Feb 25 2024
 *
 * Summary:
 * Description:
 */


sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Slots : Screen("slots")
    object Details : Screen("details/{slotId}") {
        fun createRoute(slotId: String) = "details/$slotId"
    }
}


