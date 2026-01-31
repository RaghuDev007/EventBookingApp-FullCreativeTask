package com.example.eventbookingapp.fullcreativetask.viewModel

/**
 * Author: Raghavendra K
 * Updated on: Feb 25 2024
 *
 * Summary:
 * Description:
 */


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.eventbookingapp.fullcreativetask.EventRepository
import com.example.eventbookingapp.fullcreativetask.UiState
import com.example.eventbookingapp.fullcreativetask.model.CreateEventRequest
import com.example.eventbookingapp.fullcreativetask.model.Event
import com.example.eventbookingapp.fullcreativetask.model.SlotDto
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BookingViewModel @Inject constructor(
    private val repo: EventRepository
) : ViewModel() {

    private var slots: List<SlotDto> = emptyList()

    fun setSlots(list: List<SlotDto>) { slots = list }



    private val _bookingState = MutableStateFlow<UiState<Event>>(UiState.Idle)
    val bookingState = _bookingState.asStateFlow()

    fun resetBookingState() {
        _bookingState.value = UiState.Idle
    }
    private val _selectedSlot = MutableStateFlow<SlotDto?>(null)
    val selectedSlot = _selectedSlot.asStateFlow()

    fun setSelectedSlot(slot: SlotDto) {
        _selectedSlot.value = slot
    }


    fun getSlotOrNull(slotId: String): SlotDto? =
        slots.firstOrNull { it.slotId == slotId }

    fun getSlot(slotId: String): SlotDto? =
        slots.firstOrNull { it.slotId == slotId }

    fun bookEvent(name: String, phone: String, slot: SlotDto) {

        if (name.isBlank()) {
            _bookingState.value = UiState.Error("Name is required")
            return
        }
        if (phone.length != 10) {
            _bookingState.value = UiState.Error("Phone must be 10 digits")
            return
        }

        viewModelScope.launch {
            _bookingState.value = UiState.Loading
            try {
                val event = repo.createEvent(
                    CreateEventRequest(
                        customerName = name,
                        phoneNumber = phone,
                        slotId = slot.slotId
                    )
                )
                _bookingState.value = UiState.Success(event)
            } catch (e: Exception) {
                _bookingState.value = UiState.Error(e.message ?: "Booking failed")
            }
        }
    }
}
