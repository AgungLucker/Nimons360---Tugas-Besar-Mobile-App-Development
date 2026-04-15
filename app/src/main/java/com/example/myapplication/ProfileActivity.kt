package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.myapplication.gsonDataSerializer.BaseResponse
import com.example.myapplication.gsonDataSerializer.UserData
import com.example.myapplication.service.RestApi
import com.example.myapplication.service.ServiceBuilder
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ProfileActivity : AppCompatActivity() {

    private lateinit var profileName: TextView
    private lateinit var userEmail: TextView
    private lateinit var nameInitial: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        val btnBack = findViewById<ImageButton>(R.id.btnBack)
        val btnLogout = findViewById<Button>(R.id.btnLogout)
        profileName = findViewById(R.id.tvProfileName)
        userEmail = findViewById(R.id.tvProfileEmail)
        nameInitial = findViewById(R.id.profileInitial)

        fetchUserProfile()

        btnBack?.setOnClickListener {
            finish()
        }

        btnLogout.setOnClickListener {
            logout()
        }
    }

    private fun fetchUserProfile() {
        val service = ServiceBuilder.buildService(RestApi::class.java)
        service.getMyProfile().enqueue(object : Callback<BaseResponse<UserData>> {
            override fun onResponse(
                call: Call<BaseResponse<UserData>>,
                response: Response<BaseResponse<UserData>>
            ) {
                if (response.isSuccessful) {
                    val user = response.body()?.data
                    user?.let {
                        profileName.text = it.fullName
                        userEmail.text = it.email
                        nameInitial.text = it.fullName.take(1).uppercase()
                        
                        // Update data lokal agar tetap sinkron
                        SharedDataManager.get().edit().apply {
                            putString("fullname", it.fullName)
                            putString("email", it.email)
                            apply()
                        }
                    }
                } else if (response.code() == 401) {
                    logout()
                } else {
                    Toast.makeText(this@ProfileActivity, "Gagal memuat profil", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<BaseResponse<UserData>>, t: Throwable) {
                Toast.makeText(this@ProfileActivity, "Kesalahan jaringan", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun logout() {
        // Bersihkan data session
        val prefs = SharedDataManager.get()
        prefs.edit().clear().apply()

        // Kembali ke Login dan hapus history
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}
