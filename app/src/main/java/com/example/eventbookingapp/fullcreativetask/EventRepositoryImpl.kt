package com.example.eventbookingapp.fullcreativetask

/**
 * Author: Raghavendra K
 * Updated on: Feb 25 2024
 *
 * Summary:
 * Description:
 */


import com.example.eventbookingapp.fullcreativetask.model.SlotDto
import com.example.eventbookingapp.fullcreativetask.model.CreateEventRequest
import com.example.eventbookingapp.fullcreativetask.model.Event

class EventRepositoryImpl(
    private val api: EventApi
) : EventRepository {

    override suspend fun getSlots(): List<SlotDto> = api.getSlots()

    override suspend fun createEvent(request: CreateEventRequest): Event =
        api.createEvent(request)

    override suspend fun getEvents(): List<Event> =
        api.getBookedEvents()
}

