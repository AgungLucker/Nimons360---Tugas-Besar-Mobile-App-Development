package com.example.myapplication.service

import com.example.myapplication.gsonDataSerializer.BaseResponse
import com.example.myapplication.gsonDataSerializer.LoginRequest
import com.example.myapplication.gsonDataSerializer.LoginResponse
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.Headers
import retrofit2.http.POST

interface RestApi {

    @Headers(
        "Content-Type: application/json",
        "No-Authentication: true"
    )
    @POST("api/login")
    fun loginUser(@Body request: LoginRequest): Call<BaseResponse<LoginResponse>>
}