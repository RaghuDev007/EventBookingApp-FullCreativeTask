package com.example.eventbookingapp.fullcreativetask.model

/**
 * Author: Raghavendra K
 * Updated on: Feb 25 2024
 *
 * Summary:
 * Description:
 */

// Booking.kt
data class SlotDto(
    val slotId: String,
    val name: String,
    val startTime: String,
    val endTime: String
)

// CreateEventRequest.kt
data class CreateEventRequest(
    val customerName: String,
    val phoneNumber: String,
    val slotId: String
)

// Event.kt
data class Event(
    val customerName: String,
    val phoneNumber: String,
    val slotTime: String
)

