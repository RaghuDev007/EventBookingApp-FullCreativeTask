package com.example.eventbookingapp.fullcreativetask.ui

/**
 * Author: Raghavendra K
 * Updated on: Feb 25 2024
 *
 * Summary:
 * Description:
 */


import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.eventbookingapp.fullcreativetask.ui.customer.BookingScreen
import com.example.eventbookingapp.fullcreativetask.ui.home.HomeScreen
import com.example.eventbookingapp.fullcreativetask.ui.slots.SlotScreen
import com.example.eventbookingapp.fullcreativetask.viewModel.BookingViewModel
import com.example.eventbookingapp.fullcreativetask.viewModel.HomeViewModel
import com.example.eventbookingapp.fullcreativetask.viewModel.SlotViewModel

import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val nav = rememberNavController()

            NavHost(navController = nav, startDestination = Screen.Home.route) {

                composable(Screen.Home.route) {
                    val homeVM: HomeViewModel = hiltViewModel()
                    HomeScreen(homeVM) { nav.navigate(Screen.Slots.route) }
                }

                composable(Screen.Slots.route) {
                    val slotVM: SlotViewModel = hiltViewModel()


                    val parentEntry = remember { nav.getBackStackEntry(Screen.Slots.route) }
                    val bookingVM: BookingViewModel = hiltViewModel(parentEntry)

                    SlotScreen(
                        viewModel = slotVM,
                        bookingVM = bookingVM
                    ) { slot ->
                        nav.navigate(Screen.Details.createRoute(slot.slotId))
                    }
                }

                composable(
                    route = Screen.Details.route,
                    arguments = listOf(navArgument("slotId") { type = NavType.StringType })
                ) { backStack ->


                    val parentEntry = remember(backStack) { nav.getBackStackEntry(Screen.Slots.route) }
                    val bookingVM: BookingViewModel = hiltViewModel(parentEntry)

                    val slotId = backStack.arguments?.getString("slotId") ?: return@composable
                    val slot = bookingVM.getSlot(slotId)

                    if (slot == null) {
                        LaunchedEffect(Unit) { nav.popBackStack() }
                        return@composable
                    }

                    BookingScreen(slot, bookingVM) {
                        nav.popBackStack(Screen.Home.route, false)
                    }
                }
            }
        }

    }
}
