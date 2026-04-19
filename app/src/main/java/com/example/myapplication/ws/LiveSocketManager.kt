package com.example.myapplication.ws

import io.socket.client.IO
import io.socket.client.Socket
import org.json.JSONObject

class LiveSocketManager(
    private val url: String,
    private val familyId: Int,
    private val userId: Int,
    private val onLiveStarted: (userId: Int, roomId: String) -> Unit,
    private val onLiveStopped: (userId: Int) -> Unit
) {
    private var mSocket: Socket? = null

    fun connect() {
        try {
            mSocket = IO.socket(url)

            mSocket?.on(Socket.EVENT_CONNECT) {
                // Begitu konek, langsung SUBSCRIBE
                val data = JSONObject().apply {
                    put("familyId", familyId)
                    put("userId", userId)
                }
                mSocket?.emit("subscribe_family", data)
            }

            // Dengerin broadcast dari server.js kamu
            mSocket?.on("live_status_$familyId") { args ->
                val data = args[0] as JSONObject
                val type = data.getString("type")
                val hostId = data.getInt("userId")

                if (type == "START") {
                    val roomId = data.getString("roomId")
                    onLiveStarted(hostId, roomId)
                } else {
                    onLiveStopped(hostId)
                }
            }

            mSocket?.connect()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun disconnect() {
        mSocket?.disconnect()
        mSocket?.off()
    }
}