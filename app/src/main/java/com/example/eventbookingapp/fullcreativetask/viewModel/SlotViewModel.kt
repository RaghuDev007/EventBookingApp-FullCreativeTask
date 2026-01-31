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
import com.example.eventbookingapp.fullcreativetask.model.SlotDto

import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SlotViewModel @Inject constructor(
    private val repo: EventRepository
) : ViewModel() {

    private val _slotsState = MutableStateFlow<UiState<List<SlotDto>>>(UiState.Idle)
    val slotsState = _slotsState.asStateFlow()

    private val _selectedSlotId = MutableStateFlow<String?>(null)
    val selectedSlotId = _selectedSlotId.asStateFlow()

    fun loadSlots() {
        viewModelScope.launch {
            _slotsState.value = UiState.Loading
            try {
                val slots = repo.getSlots()
                _slotsState.value = UiState.Success(slots)
            } catch (e: Exception) {
                _slotsState.value = UiState.Error(e.message ?: "Failed to load slots")
            }
        }
    }

    fun select(slotId: String) {
        _selectedSlotId.value = slotId
    }
}

