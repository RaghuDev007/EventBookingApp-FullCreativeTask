package com.example.eventbookingapp.fullcreativetask.ui.slots

/**
 * Author: Raghavendra K
 * Updated on: Feb 25 2024
 *
 * Summary:
 * Description:
 */

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.eventbookingapp.fullcreativetask.model.SlotDto
import com.example.eventbookingapp.fullcreativetask.viewModel.SlotViewModel
import com.example.eventbookingapp.fullcreativetask.UiState
import com.example.eventbookingapp.fullcreativetask.viewModel.BookingViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SlotScreen(
    viewModel: SlotViewModel,
    bookingVM: BookingViewModel,
    onSlotConfirmed: (SlotDto) -> Unit
) {
    val state by viewModel.slotsState.collectAsState()
    val selectedId by viewModel.selectedSlotId.collectAsState()

    LaunchedEffect(Unit) { viewModel.loadSlots() }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Select a Slot") }) }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when (state) {
                is UiState.Loading -> {
                    CircularProgressIndicator(Modifier.align(Alignment.Center))
                }

                is UiState.Error -> {
                    val msg = (state as UiState.Error).message
                    Column(
                        Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(msg, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(12.dp))
                        Button(onClick = { viewModel.loadSlots() }) { Text("Retry") }
                    }
                }

                is UiState.Success -> {
                    val slots = (state as UiState.Success<List<SlotDto>>).data

                    // ✅ IMPORTANT for Option B
                    LaunchedEffect(slots) {
                        bookingVM.setSlots(slots)
                    }

                    Column(Modifier.fillMaxSize().padding(16.dp)) {

                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            items(slots.size) { index ->
                                val slot = slots[index]
                                val isSelected = slot.slotId == selectedId

                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { viewModel.select(slot.slotId) },
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isSelected)
                                            MaterialTheme.colorScheme.primaryContainer
                                        else
                                            MaterialTheme.colorScheme.surfaceVariant
                                    ),
                                    border = if (isSelected)
                                        BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                                    else null
                                ) {
                                    Column(Modifier.padding(16.dp)) {
                                        Text(slot.name, style = MaterialTheme.typography.titleMedium)
                                        Spacer(Modifier.height(6.dp))
                                        Text("${slot.startTime} - ${slot.endTime}")
                                        if (isSelected) {
                                            Spacer(Modifier.height(8.dp))
                                            Text("Selected", style = MaterialTheme.typography.labelMedium)
                                        }
                                    }
                                }

                            }
                        }

                        val selected = slots.firstOrNull { it.slotId == selectedId }

                        Button(
                            onClick = {
                                if (selected != null) onSlotConfirmed(selected)
                            },
                            enabled = selected != null,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Continue")
                        }
                    }
                }

                else -> Unit
            }
        }
    }
}
