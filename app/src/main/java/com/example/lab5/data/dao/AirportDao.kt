package com.example.lab5.data.dao

import androidx.room.Dao
import androidx.room.Query
import com.example.lab5.data.entity.AirportEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AirportDao {

    @Query("SELECT * FROM airport")
    fun getAll(): Flow<List<AirportEntity>>

    @Query("""
        SELECT * FROM airport 
        WHERE iata_code LIKE :query 
        OR name LIKE :query
    """)
    fun search(query: String): Flow<List<AirportEntity>>

    @Query("SELECT * FROM airport WHERE iata_code = :code LIMIT 1")
    suspend fun getByCode(code: String): AirportEntity?
}