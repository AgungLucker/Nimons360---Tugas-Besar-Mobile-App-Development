package com.example.myapplication.service

import com.example.myapplication.JoinFamilyRequest
import com.example.myapplication.gsonDataSerializer.BaseResponse
import com.example.myapplication.gsonDataSerializer.CreateFamilyRequest
import com.example.myapplication.gsonDataSerializer.CreateMeetingRequest
import com.example.myapplication.gsonDataSerializer.Families
import com.example.myapplication.gsonDataSerializer.JoinRoomRes
import com.example.myapplication.gsonDataSerializer.LeaveFamilyRequest
import com.example.myapplication.gsonDataSerializer.LoginRequest
import com.example.myapplication.gsonDataSerializer.LoginResponse
import com.example.myapplication.gsonDataSerializer.StopLiveRequest
import com.example.myapplication.gsonDataSerializer.UpdateProfileRequest
import com.example.myapplication.gsonDataSerializer.UserData
import com.example.myapplication.gsonDataSerializer.joinMeetingRequest
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path

interface RestApi {

    @Headers(
        "Content-Type: application/json",
        "No-Authentication: true"
    )
    @POST("api/login")
    fun loginUser(@Body request: LoginRequest): Call<BaseResponse<LoginResponse>>

    @GET("api/me")
    fun getMyProfile(): Call<BaseResponse<UserData>>

    @PATCH("api/me")
    fun updateMyProfile(@Body request: UpdateProfileRequest): Call<BaseResponse<UserData>>
    @GET("api/me/families")
    fun allMyFamilies(): Call<BaseResponse<List<Families>>>

    @GET("api/families/discover")
    fun randomFiveFams(): Call<BaseResponse<List<Families>>>

    @GET("api/families")
    fun allFamilies(): Call<BaseResponse<List<Families>>>

    @POST("api/families")
    fun createFamily(@Body request: CreateFamilyRequest): Call<BaseResponse<Families>>

    @GET("api/families/{familyId}")
    fun getFamilyDetail(@Path("familyId") familyId:Int): Call<BaseResponse<Families>>

    @POST("api/families/join")
    fun joinFamily(@Body request: JoinFamilyRequest): Call<BaseResponse<Any>>

    @POST("api/families/leave")
    fun leaveFamily(@Body request: LeaveFamilyRequest): Call<BaseResponse<Any>>

    @Headers(
        "No-Authentication: true"
    )
    @POST("create-room")
    fun createRoom(@Body request: CreateMeetingRequest): Call<BaseResponse<JoinRoomRes>>

    @POST("join-room")
    fun joinRoom(@Body request: joinMeetingRequest): Call<BaseResponse<JoinRoomRes>>

    @POST("/stop-live")
    fun stopLiveRoom(@Body request: StopLiveRequest): Call<Any>
}