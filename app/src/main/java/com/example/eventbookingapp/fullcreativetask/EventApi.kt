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

interface EventApi {
    suspend fun getSlots(): List<SlotDto>
    suspend fun createEvent(request: CreateEventRequest): Event
    suspend fun getBookedEvents(): List<Event>
}

