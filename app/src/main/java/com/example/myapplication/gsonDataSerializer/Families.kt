package com.example.myapplication.gsonDataSerializer

import com.google.gson.annotations.SerializedName

data class Families (
    @SerializedName("id")
    val id: Int,

    @SerializedName("name")
    val name: String,

    @SerializedName("iconUrl")
    val iconUrl: String,

    val isMember: Boolean = false,

    @SerializedName("familyCode")
    val familyCode: String = "",

    @SerializedName("createdAt")
    val createdAt: String,

    @SerializedName("updatedAt")
    val updatedAt: String = "",

    @SerializedName("members")
    val members: List<Member>,
)

data class Member(
    @SerializedName("id")
    val id: Int = -1,

    @SerializedName("fullName")
    val fullName: String,

    @SerializedName("email")
    val email: String,

    @SerializedName("joinedAt")
    val joinedAt: String = ""
)