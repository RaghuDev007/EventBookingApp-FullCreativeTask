package com.example.eventbookingapp.fullcreativetask.di

/**
 * Author: Raghavendra K
 * Updated on: Feb 25 2024
 *
 * Summary:
 * Description:
 */


import com.example.eventbookingapp.fullcreativetask.EventApi
import com.example.eventbookingapp.fullcreativetask.EventRepository
import com.example.eventbookingapp.fullcreativetask.EventRepositoryImpl
import com.example.eventbookingapp.fullcreativetask.MockEventApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideApi(): EventApi = MockEventApi()

    @Provides
    @Singleton
    fun provideRepo(api: EventApi): EventRepository =
        EventRepositoryImpl(api)
}
