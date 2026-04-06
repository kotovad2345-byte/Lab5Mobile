package com.example.lab5.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.lab5.data.entity.FavoriteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteDao {

    @Query("SELECT * FROM favorite")
    fun getAll(): Flow<List<FavoriteEntity>>

    @Insert
    suspend fun insert(fav: FavoriteEntity)

    @Query("DELETE FROM favorite WHERE departure_code = :dep AND destination_code = :dest")
    suspend fun delete(dep: String, dest: String)

    @Query("""
        SELECT EXISTS(
            SELECT 1 FROM favorite 
            WHERE departure_code = :dep 
            AND destination_code = :dest
        )
    """)
    suspend fun isFavorite(dep: String, dest: String): Boolean
}