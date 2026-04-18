package com.example.myapplication.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity("pinned_families")
data class PinnedFamilyEntity(
    @PrimaryKey val familyId: Int
)