package com.example.lab5.domain.model

import com.example.lab5.data.entity.AirportEntity

data class Flight(
    val id: String,
    val departure: AirportEntity,
    val arrival: AirportEntity
)