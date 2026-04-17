package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.example.myapplication.gsonDataSerializer.BaseResponse
import com.example.myapplication.gsonDataSerializer.UpdateProfileRequest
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
        val badgeEdit = findViewById<CardView>(R.id.badgeEdit)

        val userId = SharedDataManager.get().getString("userId", "") ?: ""
        if (userId.isNotEmpty()) {
            val userIdInt = userId.toIntOrNull() ?: 0
            val colorInt = getColorByIndex(userIdInt)
            findViewById<TextView>(R.id.profileInitial)?.let { textView ->
                textView.backgroundTintList = android.content.res.ColorStateList.valueOf(colorInt)
            }
        }


        fetchUserProfile()

        btnBack?.setOnClickListener {
            finish()
        }

        btnLogout.setOnClickListener {
            logout()
        }

        badgeEdit.setOnClickListener {
            val bottomSheet = EditProfileFragment(
                currentName = profileName.text.toString()
            ) { newName ->
                profileName.text = newName
                nameInitial.text = newName.take(1).uppercase()

                updateUserProfile(newName)
            }
            bottomSheet.show(supportFragmentManager, "EditNameBottomSheet")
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
                    //logout()
                    handleSessionExpired()
                } else {
                    Toast.makeText(this@ProfileActivity, "Gagal memuat profil", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<BaseResponse<UserData>>, t: Throwable) {
                Toast.makeText(this@ProfileActivity, "Kesalahan jaringan", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun updateUserProfile(newName: String) {
        val service = ServiceBuilder.buildService(RestApi::class.java)
        val request = UpdateProfileRequest(fullName = newName)

        service.updateMyProfile(request).enqueue(object : Callback<BaseResponse<UserData>> {
            override fun onResponse(
                call: Call<BaseResponse<UserData>>,
                response: Response<BaseResponse<UserData>>
            ) {
                if (response.isSuccessful) {
                    SharedDataManager.get().edit().apply {
                        putString("fullname", newName)
                        apply()
                    }
                    Toast.makeText(this@ProfileActivity, "Profil berhasil diperbarui", Toast.LENGTH_SHORT).show()
                }  else if (response.code() == 401) {
                    logout()
                } else {
                    Toast.makeText(this@ProfileActivity, "Gagal memperbarui profil", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<BaseResponse<UserData>>, t: Throwable) {
                val oldName = SharedDataManager.get().getString("fullname", "") ?: ""
                profileName.text = oldName
                nameInitial.text = oldName.take(1).uppercase()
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
