package com.example.myapplication.ws

import android.util.Log
import io.socket.client.IO
import io.socket.client.Socket
import org.json.JSONObject

class LiveSocketManager(
    private val url: String,
    private val userId: Int,
    private val onLiveStarted: (hostId: Int, roomId: String) -> Unit,
    private val onLiveStopped: (hostId: Int) -> Unit
) {
    private var mSocket: Socket? = null

    fun connect() {
        try {
            mSocket = IO.socket(url)

            mSocket?.on(Socket.EVENT_CONNECT) {
                Log.d("SOCKET", "Connected to Server")

                val data = JSONObject().apply {
                    put("userId", userId)
                }
                mSocket?.emit("subscribe", data)
            }

            mSocket?.on("live_notification") { args ->
                val data = args[0] as JSONObject
                val type = data.getString("type")
                val hostId = data.getInt("hostId")

                if (type == "START") {
                    val roomId = data.getString("roomId")
                    onLiveStarted(hostId, roomId)
                } else if (type == "END") {
                    onLiveStopped(hostId)
                }
            }

            mSocket?.on(Socket.EVENT_DISCONNECT) {
                Log.d("SOCKET", "Disconnected from Server")
            }

            mSocket?.connect()
        } catch (e: Exception) {
            Log.e("SOCKET", "Error: ${e.message}")
            e.printStackTrace()
        }
    }

    fun disconnect() {
        mSocket?.off("live_notification")
        mSocket?.disconnect()
    }
}