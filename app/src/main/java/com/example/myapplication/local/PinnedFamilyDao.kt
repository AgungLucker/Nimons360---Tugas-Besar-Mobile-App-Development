package com.example.myapplication.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface PinnedFamilyDao{
    @Query("SELECT familyId FROM pinned_families ORDER BY familyId ASC")
    fun getAllPinnedIds(): List<Int>

    @Insert
    fun insertPinned(entity: PinnedFamilyEntity)

    @Query("DELETE FROM pinned_families WHERE familyId = :familyId")
    fun deletePinned(familyId: Int)

    @Query("SELECT EXISTS(SELECT * FROM pinned_families WHERE familyId = :familyId)")
    fun isPinned(familyId: Int): Boolean
}