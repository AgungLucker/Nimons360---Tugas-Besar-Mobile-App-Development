package com.example.myapplication.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface FavoriteLocationDao {
    @Query("SELECT * FROM favorite_locations WHERE ownerUserId = :ownerUserId ORDER BY createdAt DESC")
    fun getByOwner(ownerUserId: Int): List<FavoriteLocationEntity>

    @Insert
    fun insert(entity: FavoriteLocationEntity): Long

    @Query("DELETE FROM favorite_locations WHERE id = :id")
    fun deleteById(id: Long)
}