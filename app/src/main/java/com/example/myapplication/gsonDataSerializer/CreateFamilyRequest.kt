package com.example.myapplication.gsonDataSerializer
import com.google.gson.annotations.SerializedName

data class CreateFamilyRequest(
    val name: String,
    val iconUrl: String
)