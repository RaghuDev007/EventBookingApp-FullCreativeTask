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

class MockEventRepository(
    var slotsResult: Result<List<SlotDto>> = Result.success(emptyList()),
    var createEventResult: Result<Event> = Result.success(
        Event(customerName = "x", phoneNumber = "9999999999", slotTime = "09:00 - 10:00")
    ),
    var eventsResult: Result<List<Event>> = Result.success(emptyList())
) : EventRepository {

    override suspend fun getSlots(): List<SlotDto> =
        slotsResult.getOrElse { throw it }

    override suspend fun createEvent(request: CreateEventRequest): Event =
        createEventResult.getOrElse { throw it }

    override suspend fun getEvents(): List<Event> =
        eventsResult.getOrElse { throw it }
}
