package com.example.myapplication.gsonDataSerializer

import com.google.gson.annotations.SerializedName

data class LoginResponse(
    @SerializedName("token")
    val token: String,

    @SerializedName("expiresAt")
    val expiresAt: String,

    @SerializedName("user")
    val user: UserData
)

data class UserData(
    @SerializedName("id")
    val id: Int,

    @SerializedName("nim")
    val nim: String,

    @SerializedName("email")
    val email: String,

    @SerializedName("fullName")
    val fullName: String
)