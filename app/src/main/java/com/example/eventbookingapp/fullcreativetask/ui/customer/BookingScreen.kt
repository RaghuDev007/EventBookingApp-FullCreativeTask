package com.example.eventbookingapp.fullcreativetask.ui.customer

/**
 * Author: Raghavendra K
 * Updated on: Feb 25 2024
 *
 * Summary:
 * Description:
 */

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.unit.dp
import com.example.eventbookingapp.fullcreativetask.UiState
import com.example.eventbookingapp.fullcreativetask.model.SlotDto
import com.example.eventbookingapp.fullcreativetask.viewModel.BookingViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalComposeUiApi::class
)
@Composable
fun BookingScreen(
    slot: SlotDto,
    bookingVM: BookingViewModel,
    onDone: () -> Unit
) {
    // -------------------- UI STATE --------------------
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var phoneError by remember { mutableStateOf<String?>(null) }
    var showSuccess by remember { mutableStateOf(false) }

    val bookingState by bookingVM.bookingState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    val isLoading = bookingState is UiState.Loading
    val slotTime = "${slot.startTime} - ${slot.endTime}"
    val scope = rememberCoroutineScope()

    // -------------------- VALIDATION --------------------
    fun isValidPhone(phone: String): Boolean {
        // India-friendly: starts with 6–9 and exactly 10 digits
        return phone.matches(Regex("^[6-9][0-9]{9}$"))
    }

    // -------------------- SIDE EFFECTS --------------------
    LaunchedEffect(bookingState) {
        when (bookingState) {
            is UiState.Success<*> -> {
                showSuccess = true
                delay(1000) // small success animation delay
                bookingVM.resetBookingState()
                onDone()
            }

            is UiState.Error -> {
                snackbarHostState.showSnackbar(
                    (bookingState as UiState.Error).message
                )
            }

            else -> Unit
        }
    }

    // -------------------- UI --------------------
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Customer Details") })
        },
        snackbarHost = {
            SnackbarHost(snackbarHostState)
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            AnimatedVisibility(
                visible = showSuccess,
                enter = fadeIn() + scaleIn(),
                exit = fadeOut()
            ) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "✅ Booking Confirmed!",
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }

            Text(
                text = "Slot: $slotTime",
                style = MaterialTheme.typography.titleMedium
            )

            // -------------------- NAME --------------------
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Name") },
                modifier = Modifier.fillMaxWidth()
            )

            // -------------------- PHONE --------------------
            OutlinedTextField(
                value = phone,
                onValueChange = {
                    phone = it.filter(Char::isDigit).take(10)
                    phoneError = null
                },
                label = { Text("Phone") },
                isError = phoneError != null,
                supportingText = {
                    phoneError?.let {
                        Text(it, color = MaterialTheme.colorScheme.error)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            // -------------------- BUTTON --------------------
            Button(
                onClick = {
                    keyboardController?.hide()
                    focusManager.clearFocus()

                    // Validation
                    if (name.isBlank()) {
                        scope.launch {
                            snackbarHostState.showSnackbar("Name is required")
                        }
                        return@Button
                    }

                    if (!isValidPhone(phone)) {
                        phoneError = "Enter a valid 10-digit mobile number"
                        return@Button
                    }

                    // Prevent double booking
                    if (isLoading) return@Button

                    bookingVM.bookEvent(name, phone, slot)
                },
                enabled = !isLoading,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text("Booking...")
                } else {
                    Text("Book Event")
                }
            }
        }
    }
}
