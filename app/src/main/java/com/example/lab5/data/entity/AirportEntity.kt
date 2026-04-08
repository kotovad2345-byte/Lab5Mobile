package com.example.lab5.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "airport")
data class AirportEntity(
    @PrimaryKey val id: Int,
    val iata_code: String,
    val name: String,
    val passengers: Int
)