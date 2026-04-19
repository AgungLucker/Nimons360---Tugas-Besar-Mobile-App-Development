package com.example.myapplication.gsonDataSerializer

import com.google.gson.annotations.SerializedName

data class JoinRoomRes (
    @SerializedName("token")
    val token: String,

    @SerializedName("roomId")
    val roomId: String
)

data class StopLiveRequest(
    val userId: Int,
    val roomId: String
)