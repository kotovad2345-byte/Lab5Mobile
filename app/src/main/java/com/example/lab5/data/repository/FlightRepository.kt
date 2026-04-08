package com.example.lab5.data.repository

import com.example.lab5.data.dao.AirportDao
import com.example.lab5.data.dao.FavoriteDao
import com.example.lab5.data.entity.AirportEntity
import com.example.lab5.data.entity.FavoriteEntity
import com.example.lab5.domain.model.Flight
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FlightRepository(
    private val airportDao: AirportDao,
    private val favoriteDao: FavoriteDao
) {

    fun getAllAirports(): Flow<List<AirportEntity>> =
        airportDao.getAll()

    fun searchAirports(query: String): Flow<List<AirportEntity>> =
        airportDao.search("%$query%")

    suspend fun getAirportByCode(code: String): AirportEntity? =
        airportDao.getByCode(code)

    fun getFlights(departureCode: String): Flow<List<Flight>> =
        airportDao.getAll().map { airports ->
            val departure = airports.find { it.iata_code == departureCode }

            if (departure == null) emptyList()
            else airports
                .filter { it.iata_code != departureCode }
                .mapIndexed { index, it ->
                    Flight(
                        id = "FL-${index + 1}",
                        departure = departure,
                        arrival = it
                    )
                }
        }

    fun getFavorites(): Flow<List<FavoriteEntity>> =
        favoriteDao.getAll()

    suspend fun toggleFavorite(dep: String, dest: String) {
        val exists = favoriteDao.isFavorite(dep, dest)
        if (exists) {
            favoriteDao.delete(dep, dest)
        } else {
            favoriteDao.insert(FavoriteEntity(0, dep, dest))
        }
    }
}