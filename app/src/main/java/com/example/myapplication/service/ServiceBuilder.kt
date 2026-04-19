package com.example.myapplication.service

import com.example.myapplication.SharedDataManager
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ServiceBuilder {
    private val authInterceptor = Interceptor { chain ->
        val request = chain.request()
        val newRequest = request.newBuilder()

        if (request.header("No-Authentication") == null) {
            val token = SharedDataManager.get().getString("access_token", "")
            newRequest.addHeader("Authorization", "Bearer $token")
        }
        chain.proceed(newRequest.build())
    }

    private val client = OkHttpClient.Builder().addInterceptor(authInterceptor).build()

    private val mainRetrofit = Retrofit.Builder()
        .baseUrl("https://mad.labpro.hmif.dev/")
        .addConverterFactory(GsonConverterFactory.create())
        .client(client)
        .build()

    private val liveRetrofit = Retrofit.Builder()
        .baseUrl("https://synopses-colt-matted.ngrok-free.dev/")
        .addConverterFactory(GsonConverterFactory.create())
        .client(client)
        .build()

    fun <T> buildService(service: Class<T>): T {
        return mainRetrofit.create(service)
    }

    fun <T> buildLiveService(service: Class<T>): T {
        return liveRetrofit.create(service)
    }
}