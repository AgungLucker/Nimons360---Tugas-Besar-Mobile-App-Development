package com.example.myapplication.livestream

import android.Manifest
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.example.myapplication.R
import com.example.myapplication.SharedDataManager
import com.example.myapplication.gsonDataSerializer.StopLiveRequest
import com.example.myapplication.service.RestApi
import com.example.myapplication.service.ServiceBuilder
import live.videosdk.rtc.android.Meeting
import live.videosdk.rtc.android.Participant
import live.videosdk.rtc.android.Stream
import live.videosdk.rtc.android.VideoSDK
import live.videosdk.rtc.android.VideoView
import live.videosdk.rtc.android.listeners.MeetingEventListener
import live.videosdk.rtc.android.listeners.ParticipantEventListener
import org.json.JSONObject
import org.webrtc.VideoTrack
import retrofit2.Call
import retrofit2.Response
import retrofit2.Callback

class MeetingActivity : AppCompatActivity() {

    private var meeting: Meeting? = null
    private var videoContainer: FrameLayout? = null
    private var tvWaiting: TextView? = null
    private var tvStatus: TextView? = null

    private var isHost: Boolean = false
    private var isFrontCamera: Boolean = true
    private var isMeetingJoined: Boolean = false
    private var token: String = ""
    private var roomId: String = ""

    companion object {
        private const val PERMISSION_REQUEST_CODE = 100
        private val REQUIRED_PERMISSIONS = arrayOf(
            Manifest.permission.CAMERA,
            Manifest.permission.RECORD_AUDIO
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_meeting)

        token = intent.getStringExtra("EXTRA_TOKEN") ?: ""
        roomId = intent.getStringExtra("EXTRA_ROOM_ID") ?: ""
        isHost = intent.getBooleanExtra("EXTRA_IS_HOST", false)

        if (token.isEmpty() || roomId.isEmpty()) {
            Toast.makeText(this, "Gagal masuk: Token atau Room ID tidak ditemukan!", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        videoContainer = findViewById(R.id.videoContainer)
        tvWaiting = findViewById(R.id.tvWaiting)
        tvStatus = findViewById(R.id.tvStatus)
        val btnEnd = findViewById<Button>(R.id.btnEnd)
        val btnRotateCamera = findViewById<Button>(R.id.btnRotateCamera)

        btnEnd.text = if (isHost) "Hentikan Live" else "Keluar"

        if (isHost) {
            tvStatus?.visibility = View.VISIBLE
            btnRotateCamera.visibility = View.VISIBLE
        } else {
            tvWaiting?.visibility = View.VISIBLE
            tvWaiting?.text = "Menunggu Host memulai kamera..."
        }

        btnEnd.setOnClickListener {
            if (isMeetingJoined) {
                if (isHost) {
                    meeting?.end()
                    notifyServerLiveEnded()
                }
                else{
                    meeting?.leave()
                }
            }
            finish()
        }

        btnRotateCamera.setOnClickListener {
            if (isMeetingJoined) {
                meeting?.changeWebcam()
                isFrontCamera = !isFrontCamera
                btnRotateCamera.text = if (isFrontCamera) "🔄 Kamera" else "🔄 Balik"
            }
        }

        if (allPermissionsGranted()) {
            initVideoSDK()
        } else {
            ActivityCompat.requestPermissions(this, REQUIRED_PERMISSIONS, PERMISSION_REQUEST_CODE)
        }
    }

    private fun initVideoSDK() {
        VideoSDK.initialize(applicationContext)
        VideoSDK.config(token)

        meeting = VideoSDK.initMeeting(
            this,
            roomId,
            if (isHost) "Host" else "Penonton",
            isHost,
            isHost,
            null,
            "CONFERENCE",
            false,
            null,
            null
        )

        meeting?.addEventListener(meetingEventListener)
        meeting?.join()
    }

    private fun allPermissionsGranted() = REQUIRED_PERMISSIONS.all {
        ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.all { it == PackageManager.PERMISSION_GRANTED }) {
                initVideoSDK()
            } else {
                Toast.makeText(this, "Izin kamera & mikrofon diperlukan", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }

    private val meetingEventListener: MeetingEventListener = object : MeetingEventListener() {

        override fun onMeetingJoined() {
            isMeetingJoined = true
            Log.d("VIDEOSDK", "Meeting joined as WebRTC!")

            runOnUiThread {
                if (isHost) {
                    meeting?.localParticipant?.pin("SHARE_AND_CAM")
                    showVideo(meeting?.localParticipant)
                }
            }
        }

        override fun onParticipantJoined(participant: Participant) {
            Log.d("VIDEOSDK", "Participant joined: ${participant.id}")

            if (!isHost) {
                participant.addEventListener(object : ParticipantEventListener() {
                    override fun onStreamEnabled(stream: Stream) {
                        if (stream.kind == "video") {
                            runOnUiThread {
                                tvWaiting?.visibility = View.GONE
                                showVideo(participant)
                            }
                        }
                    }

                    override fun onStreamDisabled(stream: Stream) {
                        if (stream.kind == "video") {
                            runOnUiThread {
                                videoContainer?.removeAllViews()
                                tvWaiting?.text = "Host mematikan kamera..."
                                tvWaiting?.visibility = View.VISIBLE
                            }
                        }
                    }
                })
            }
        }

        override fun onMeetingLeft() {
            isMeetingJoined = false
            Log.d("VIDEOSDK", "Meeting left!")
            runOnUiThread { finish() }
        }

        override fun onError(error: JSONObject?) {
            val errCode = error?.optInt("code", 0)
            val errMsg = error?.optString("message", "Unknown error")
            runOnUiThread {
                if (errCode != 3001) {
                    Toast.makeText(this@MeetingActivity, "Error: $errMsg", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun showVideo(participant: Participant?) {
        participant?.let {
            videoContainer?.removeAllViews()

            val videoView = VideoView(this)
            videoContainer?.addView(videoView)
            videoContainer?.visibility = View.VISIBLE

            for ((_, stream) in it.streams) {
                if (stream.kind == "video") {
                    videoView.addTrack(stream.track as VideoTrack)
                }
            }

            it.addEventListener(object : ParticipantEventListener() {
                override fun onStreamEnabled(stream: Stream) {
                    if (stream.kind == "video") {
                        runOnUiThread { videoView.addTrack(stream.track as VideoTrack) }
                    }
                }
                override fun onStreamDisabled(stream: Stream) {
                    if (stream.kind == "video") {
                        runOnUiThread { videoView.removeTrack() }
                    }
                }
            })
        }
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)

        videoContainer?.requestLayout()
        Log.d("VIDEOSDK", "Orientasi layar diubah, WebRTC tetap jalan.")
    }

    override fun onDestroy() {
        meeting?.removeAllListeners()
        try {
            if (isMeetingJoined) {
                if (isHost) meeting?.end() else meeting?.leave()
            } else {
                meeting?.leave()
            }
        } catch (e: Exception) {
            Log.e("VIDEOSDK", "Cleanup exception: ${e.message}")
        }
        super.onDestroy()
    }

    private fun notifyServerLiveEnded() {
        val service = ServiceBuilder.buildLiveService(RestApi::class.java)
        val currentUserId = SharedDataManager.get().getString("userId", "")?.toIntOrNull() ?: 0
        val request = StopLiveRequest(userId = currentUserId, roomId = roomId)

        service.stopLiveRoom(request).enqueue(object : Callback<Any> {
            override fun onResponse(call: Call<Any>, response: Response<Any>) {
                Log.d("LIVE_API", "Berhasil menghentikan live di server. Code: ${response.code()}")
                finish()
            }

            override fun onFailure(call: Call<Any>, t: Throwable) {
                Log.e("LIVE_API", "Gagal menghubungi server untuk stop live: ${t.message}")
                finish()
            }
        })
    }
}

