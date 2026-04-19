package com.example.myapplication.gsonDataSerializer

import com.google.gson.annotations.SerializedName

data class CreateMeetingRequest(
    @SerializedName("userId")
    val userId: Int,

    @SerializedName("allowedIds")
    val allowedIds: List<Int>
)

data class joinMeetingRequest(
    @SerializedName("userId")
    val userId: Int,

    @SerializedName("roomId")
    val roomId: String
)