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
import com.example.eventbookingapp.fullcreativetask.model.SlotDto
import com.example.eventbookingapp.fullcreativetask.viewModel.BookingViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SlotViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val slot = SlotDto("SLOT001", "Morning Slot", "09:00", "10:00")

    @Test
    fun bookEvent_invalidName_emitsIdle_thenError() = runTest {
        val repo = MockEventRepository()
        val vm = BookingViewModel(repo)

        vm.bookingState.test {
            assertTrue(awaitItem() is UiState.Idle)

            vm.bookEvent(name = "", phone = "9999999999", slot = slot)

            val err = awaitItem()
            assertTrue(err is UiState.Error)
            assertEquals("Name is required", (err as UiState.Error).message)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun bookEvent_invalidPhone_emitsIdle_thenError() = runTest {
        val repo = MockEventRepository()
        val vm = BookingViewModel(repo)

        vm.bookingState.test {
            assertTrue(awaitItem() is UiState.Idle)

            vm.bookEvent(name = "raghu", phone = "123", slot = slot)

            val err = awaitItem()
            assertTrue(err is UiState.Error)
            assertEquals("Phone must be 10 digits", (err as UiState.Error).message)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun bookEvent_success_emitsIdle_thenLoading_thenSuccess() = runTest {
        val expected = Event("raghu", "9999999999", "09:00 - 10:00")
        val repo = MockEventRepository(
            createEventResult = Result.success(expected)
        )
        val vm = BookingViewModel(repo)

        vm.bookingState.test {
            assertTrue(awaitItem() is UiState.Idle)

            vm.bookEvent(name = "raghu", phone = "9999999999", slot = slot)

            assertTrue(awaitItem() is UiState.Loading)

            val success = awaitItem()
            assertTrue(success is UiState.Success<*>)
            val event = (success as UiState.Success<Event>).data
            assertEquals(expected, event)

            cancelAndIgnoreRemainingEvents()
        }

        advanceUntilIdle()
    }

    @Test
    fun bookEvent_repoThrows_emitsIdle_thenLoading_thenError() = runTest {
        val repo = MockEventRepository(
            createEventResult = Result.failure(RuntimeException("server down"))
        )
        val vm = BookingViewModel(repo)

        vm.bookingState.test {
            assertTrue(awaitItem() is UiState.Idle)

            vm.bookEvent(name = "raghu", phone = "9999999999", slot = slot)

            assertTrue(awaitItem() is UiState.Loading)

            val err = awaitItem()
            assertTrue(err is UiState.Error)
            assertEquals("server down", (err as UiState.Error).message)

            cancelAndIgnoreRemainingEvents()
        }

        advanceUntilIdle()
    }

    @Test
    fun resetBookingState_setsIdle() = runTest {
        val repo = MockEventRepository()
        val vm = BookingViewModel(repo)

        vm.bookingState.test {
            assertTrue(awaitItem() is UiState.Idle)

            vm.bookEvent(name = "", phone = "9999999999", slot = slot) // emits Error
            assertTrue(awaitItem() is UiState.Error)

            vm.resetBookingState()
            assertTrue(awaitItem() is UiState.Idle)

            cancelAndIgnoreRemainingEvents()
        }
    }
}
