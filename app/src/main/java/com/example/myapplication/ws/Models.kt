package com.example.myapplication.ws

import com.google.gson.JsonObject
import com.google.gson.annotations.SerializedName

data class WebSocketEnvelope<T>(
    @SerializedName("type")
    val type: String,
    @SerializedName("payload")
    val payload: T,
    @SerializedName("timestamp")
    val timestamp: String
)

data class EmptyPayload(
    @SerializedName("dummy")
    val dummy: String? = null
)

data class UpdatePresencePayload(
    @SerializedName("name")
    val name: String,

    @SerializedName("latitude")
    val latitude: Double,

    @SerializedName("longitude")
    val longitude: Double,

    @SerializedName("rotation")
    val rotation: Double,

    @SerializedName("batteryLevel")
    val batteryLevel: Int,

    @SerializedName("isCharging")
    val isCharging: Boolean,

    @SerializedName("internetStatus")
    val internetStatus: String,

    @SerializedName("metadata")
    val metadata: JsonObject = JsonObject()
)

data class MemberPresencePayload(
    @SerializedName("userId")
    val userId: Int,

    @SerializedName("email")
    val email: String,

    @SerializedName("fullName")
    val fullName: String,

    @SerializedName("latitude")
    val latitude: Double,

    @SerializedName("longitude")
    val longitude: Double,

    @SerializedName("rotation")
    val rotation: Double,

    @SerializedName("batteryLevel")
    val batteryLevel: Int,

    @SerializedName("isCharging")
    val isCharging: Boolean,

    @SerializedName("internetStatus")
    val internetStatus: String,

    @SerializedName("metadata")
    val metadata: JsonObject = JsonObject()
)

data class RemoteMemberState(
    val userId: Int,
    val fullName: String,
    val email: String,
    val latitude: Double,
    val longitude: Double,
    val rotation: Double,
    val batteryLevel: Int,
    val isCharging: Boolean,
    val internetStatus: String,
    val lastSeenMillis: Long
)
