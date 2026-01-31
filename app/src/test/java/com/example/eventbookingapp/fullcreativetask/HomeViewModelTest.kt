package com.example.eventbookingapp.fullcreativetask

/**
 * Author: Raghavendra K
 * Updated on: Feb 25 2024
 *
 * Summary:
 * Description:
 */


import app.cash.turbine.test
import com.example.eventbookingapp.fullcreativetask.model.Event
import com.example.eventbookingapp.fullcreativetask.viewModel.HomeViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    @Test
    fun loadEvents_updatesEventsFlow() = runTest {
        val expected = listOf(Event("raghu", "9999999999", "09:00 - 10:00"))
        val repo = MockEventRepository(eventsResult = Result.success(expected))
        val vm = HomeViewModel(repo)

        vm.events.test {
            assertEquals(emptyList<Event>(), awaitItem())

            vm.loadEvents()
            advanceUntilIdle()

            assertEquals(expected, awaitItem())

            cancelAndIgnoreRemainingEvents()
        }
    }
}
