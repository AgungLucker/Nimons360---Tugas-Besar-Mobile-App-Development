package com.example.myapplication

import android.app.Application
import live.videosdk.rtc.android.VideoSDK

class MyApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        SharedDataManager.init(this)
        VideoSDK.initialize(this)
    }
}