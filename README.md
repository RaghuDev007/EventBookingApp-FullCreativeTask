# Event Booking App-FullCreativeTask

An Android application built using **Jetpack Compose**, **MVVM**, and **Hilt**, allowing users to:
- View available time slots
- Select and confirm a slot
- Book an event with customer details
- View booked events on the home screen

All API interactions are **fully mocked**, as per the assignment requirements.

---

## 📱 Features

- 🏠 **Home Screen**
  - Displays list of booked events
  - Empty state when no events exist
  - Floating Action Button to create a new booking

- ⏰ **Slot Selection Screen**
  - Fetches available slots (mocked API)
  - Grid-based UI
  - Slot selection with visual highlight
  - Continue button enabled only after selection
  - Error + retry handling

- 📝 **Booking Screen**
  - Enter customer name and phone number
  - Validations for empty name and invalid phone number
  - Booking confirmation
  - Success and error states handled gracefully
 
## 📁 Project Structure

```text
fullcreativetask
├── di
│   └── AppModule.kt
├── model
│   ├── Booking.kt
│   ├── CreateEventRequest.kt
│   └── SlotDto.kt
├── ui
│   ├── MainActivity.kt
│   ├── Screen.kt
│   ├── customer
│   │   └── BookingScreen.kt
│   ├── home
│   │   └── HomeScreen.kt
│   └── slots
│       └── SlotScreen.kt
├── viewModel
│   ├── BookingViewModel.kt
│   ├── HomeViewModel.kt
│   └── SlotViewModel.kt
├── EventApi.kt
├── EventRepository.kt
├── EventRepositoryImpl.kt
├── MockEventApi.kt
├── UiState.kt
└── EventBookingApp.kt


---

## 🧱 Architecture

The app follows **MVVM architecture**:

