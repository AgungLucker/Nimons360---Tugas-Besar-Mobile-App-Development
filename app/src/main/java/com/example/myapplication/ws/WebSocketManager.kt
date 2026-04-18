package com.example.myapplication.ws

import android.util.Log
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import okio.ByteString
import java.time.Instant
import java.util.concurrent.Executor
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.ScheduledFuture
import kotlin.code


class WebSocketManager(
    private val tokenProvider: () -> String?,
    private val ownPresenceProvider: () -> UpdatePresencePayload?,
    private val onMemberUpdated: (MemberPresencePayload) -> Unit,
    private val onMemberOffline: (Int) -> Unit,
    private val onConnectedChanged: (Boolean) -> Unit = {},
    private val onPong: (() -> Unit)? = null
) {
    private val gson = Gson()
    private val client = OkHttpClient.Builder().pingInterval(15, TimeUnit.SECONDS).build()

    private val scheduler = Executors.newSingleThreadScheduledExecutor()
    private var isConnected = false

    private val lastSeenMap = ConcurrentHashMap<Int, Long>()
    private var webSocket: WebSocket? = null
    private var sendPresenceTask: ScheduledFuture<*>? = null
    private var pingTask: ScheduledFuture<*>? = null
    private var pruneTask: ScheduledFuture<*>? = null


    fun connect(){
        if (isConnected) return

        val token = tokenProvider()?.takeIf { it.isNotBlank() }

        if (token == null){
            return
        }

        val WS_URL = "wss://mad.labpro.hmif.dev/ws/live"
        val request = Request.Builder()
            .url(WS_URL)
            .addHeader("Authorization", "Bearer $token")
            .build()

        webSocket = client.newWebSocket(request, socketListener)
    }


    fun disconnect(){
        stopJobs()
        isConnected = false
        webSocket?.close(1000, "client disconnect")
        webSocket = null
        onConnectedChanged(false)
    }

    fun release() {
        disconnect()
        scheduler.shutdownNow()
    }

    fun sendPing() {
        val payload = JsonObject()
        sendEnvelope("ping", payload)
    }

    fun sendCurrentPresence(){
        val payload = ownPresenceProvider() ?: return
        sendEnvelope("update_presence", payload)
    }

    fun clearRemoteState() {
        lastSeenMap.clear()
    }

    private fun startJobs(){
        stopJobs()

        sendPresenceTask = scheduler.scheduleWithFixedDelay({
            try{
                sendCurrentPresence()
            } catch (t: Throwable){
                Log.e("E", "Gagal kirim presence")
            }
        },
            0L,
            1L,
            TimeUnit.SECONDS
        )

        pingTask = scheduler.scheduleWithFixedDelay(
            {
                try{
                    sendPing()
                }catch (t: Throwable){
                    Log.e("E", "Gagal kirim presence")
                }
            },
            20L,
            20L,
            TimeUnit.SECONDS
        )

        pruneTask = scheduler.scheduleWithFixedDelay(
            {
                try {
                    pruneOfflineMembers()
                } catch (t: Throwable) {
                    Log.e("E", "Gagal prune member offline: ${t.message}", t)
                }
            },
            1L,
            1L,
            TimeUnit.SECONDS
        )
    }

    private fun stopJobs(){
        sendPresenceTask?.cancel(true)
        sendPresenceTask = null

        pingTask?.cancel(true)
        pingTask = null

        pruneTask?.cancel(true)
        pruneTask = null
    }

    private fun pruneOfflineMembers() {
        val now = System.currentTimeMillis()
        val offlineIds = lastSeenMap.entries
            .filter { now - it.value > 5_000L }
            .map { it.key }

        offlineIds.forEach { userId ->
            lastSeenMap.remove(userId)
            onMemberOffline(userId)
        }
    }


    private fun sendEnvelope(type: String, payload: Any){
        val socket = webSocket ?: return
        val envelope = WebSocketEnvelope(
            type= type,
            payload,
            Instant.now().toString()
        )

        val json = gson.toJson(envelope)
        socket.send(json)
    }

    private val socketListener = object: WebSocketListener(){
        override fun onOpen(webSocket: WebSocket, response: Response) {
            Log.d("TAG", "onOpen code=${response.code()}")
            isConnected = true
            onConnectedChanged(true)
            startJobs()
        }

        override fun onMessage(webSocket: WebSocket, text: String) {
            try{
                val json = JsonParser().parse(text).asJsonObject
                val type = json.get("type")?.asString
                val payload = json.get("payload")

                when (type) {
                    "pong" -> {
                        onPong?.invoke()
                    }

                    "member_presence_updated" -> {
                        if (payload != null && payload.isJsonObject) {
                            val member = gson.fromJson(payload, MemberPresencePayload::class.java)
                            lastSeenMap[member.userId] = System.currentTimeMillis()
                            onMemberUpdated(member)
                        }
                    }
                    else -> {
                        Log.e("E", "Unknown")
                        }
                }
            } catch(t: Throwable){
                Log.e("E", "${t}")
                }
        }

        override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
            stopJobs()
            isConnected = false
            onConnectedChanged(false)
            webSocket.close(code, reason)
        }

        override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
            stopJobs()
            isConnected = false
            onConnectedChanged(false)
            Log.d("TAG", "onClosed code=$code reason=$reason")
        }

        override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
            stopJobs()
            isConnected = false
            onConnectedChanged(false)
            Log.e("TAG", "onFailure code=${response?.code()} msg=${t.message}", t)
        }

    }


}