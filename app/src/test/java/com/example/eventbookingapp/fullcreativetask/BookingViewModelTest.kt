package com.example.eventbookingapp.fullcreativetask

/**
 * Author: Raghavendra K
 * Updated on: Feb 25 2024
 *
 * Summary:
 * Description:
 */

import app.cash.turbine.test
import com.example.eventbookingapp.fullcreativetask.model.CreateEventRequest
import com.example.eventbookingapp.fullcreativetask.model.Event
import com.example.eventbookingapp.fullcreativetask.model.SlotDto
import com.example.eventbookingapp.fullcreativetask.UiState
import com.example.eventbookingapp.fullcreativetask.viewModel.BookingViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BookingViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val slot = SlotDto("SLOT001", "Morning Slot", "09:00", "10:00")

    @Test
    fun `bookEvent emits Loading then Success when repository returns event`() = runTest {
        val repo = object : EventRepository {
            override suspend fun getSlots(): List<SlotDto> = listOf(slot)

            override suspend fun createEvent(request: CreateEventRequest): Event {
                return Event(
                    customerName = request.customerName,
                    phoneNumber = request.phoneNumber,
                    slotTime = "09:00 - 10:00"
                )
            }

            override suspend fun getEvents(): List<Event> = emptyList()
        }

        val vm = BookingViewModel(repo)

        vm.bookingState.test {
            assertEquals(UiState.Idle, awaitItem())

            vm.bookEvent("Raghu", "9999999999", slot)

            assertEquals(UiState.Loading, awaitItem())

            val success = awaitItem() as UiState.Success<Event>
            assertEquals("Raghu", success.data.customerName)
            assertEquals("9999999999", success.data.phoneNumber)
        }
    }

    @Test
    fun `bookEvent emits Loading then Error when repository throws`() = runTest {
        val repo = object : EventRepository {
            override suspend fun getSlots(): List<SlotDto> = listOf(slot)

            override suspend fun createEvent(request: CreateEventRequest): Event {
                throw IllegalStateException("Booking failed")
            }

            override suspend fun getEvents(): List<Event> = emptyList()
        }

        val vm = BookingViewModel(repo)

        vm.bookingState.test {
            assertEquals(UiState.Idle, awaitItem())

            vm.bookEvent("Raghu", "9999999999", slot)

            assertEquals(UiState.Loading, awaitItem())

            val err = awaitItem() as UiState.Error
            assertEquals("Booking failed", err.message)
        }
    }

    @Test
    fun `bookEvent emits Error immediately when name is blank`() = runTest {
        val repo = object : EventRepository {
            override suspend fun getSlots(): List<SlotDto> = listOf(slot)
            override suspend fun createEvent(request: CreateEventRequest): Event {
                throw UnsupportedOperationException()
            }
            override suspend fun getEvents(): List<Event> = emptyList()
        }

        val vm = BookingViewModel(repo)

        vm.bookingState.test {
            assertEquals(UiState.Idle, awaitItem())

            vm.bookEvent("", "9999999999", slot)

            val err = awaitItem() as UiState.Error
            assertEquals("Name is required", err.message)
        }
    }

    @Test
    fun `bookEvent emits Error immediately when phone is not 10 digits`() = runTest {
        val repo = object : EventRepository {
            override suspend fun getSlots(): List<SlotDto> = listOf(slot)
            override suspend fun createEvent(request: CreateEventRequest): Event {
                throw UnsupportedOperationException()
            }
            override suspend fun getEvents(): List<Event> = emptyList()
        }

        val vm = BookingViewModel(repo)

        vm.bookingState.test {
            assertEquals(UiState.Idle, awaitItem())

            vm.bookEvent("Raghu", "123", slot)

            val err = awaitItem() as UiState.Error
            assertEquals("Phone must be 10 digits", err.message)
        }
    }
}
