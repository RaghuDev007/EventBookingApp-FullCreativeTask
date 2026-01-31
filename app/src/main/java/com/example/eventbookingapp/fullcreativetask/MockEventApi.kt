package com.example.eventbookingapp.fullcreativetask

/**
 * Author: Raghavendra K
 * Updated on: Feb 25 2024
 *
 * Summary:
 * Description:
 */


import com.example.eventbookingapp.fullcreativetask.model.CreateEventRequest
import com.example.eventbookingapp.fullcreativetask.model.Event
import com.example.eventbookingapp.fullcreativetask.model.SlotDto
import kotlinx.coroutines.delay

class MockEventApi : EventApi {

    private val slots = listOf(
        SlotDto("SLOT001", "Morning Slot", "09:00", "10:00"),
        SlotDto("SLOT002", "Late Morning Slot", "10:00", "11:00"),
        SlotDto("SLOT003", "Afternoon Slot", "14:00", "15:00"),
        SlotDto("SLOT004", "Evening Slot", "16:00", "17:00")
    )

    private val bookedEvents = mutableListOf<Event>()

    override suspend fun getSlots(): List<SlotDto> {
        delay(500)
        return slots
    }

override suspend fun createEvent(request: CreateEventRequest): Event {
    delay(500)

    // Demo error path
    if (request.phoneNumber == "0000000000") {
        throw IllegalStateException("Slot booking failed. Please try again.")
    }

    val slot = slots.first { it.slotId == request.slotId }
    val slotTime = "${slot.startTime} - ${slot.endTime}"

    val event = Event(
        customerName = request.customerName,
        phoneNumber = request.phoneNumber,
        slotTime = slotTime
    )

    bookedEvents.add(event)
    return event
}


    override suspend fun getBookedEvents(): List<Event> {
        delay(300)
        return bookedEvents
    }
}
