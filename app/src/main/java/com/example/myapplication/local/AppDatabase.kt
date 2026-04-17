package com.example.myapplication.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [PinnedFamilyEntity::class], version = 1)
abstract class AppDatabase: RoomDatabase(){
    abstract fun pinnedFamilyDao(): PinnedFamilyDao
}