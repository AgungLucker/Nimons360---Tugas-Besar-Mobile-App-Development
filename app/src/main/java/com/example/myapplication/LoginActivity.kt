package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.myapplication.gsonDataSerializer.BaseResponse
import com.example.myapplication.gsonDataSerializer.LoginRequest
import com.example.myapplication.gsonDataSerializer.LoginResponse
import com.example.myapplication.service.RestApi
import com.example.myapplication.service.ServiceBuilder
import com.google.android.material.textfield.TextInputLayout
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import android.util.Log
class LoginActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.login)

        val buttonSignIn = findViewById<Button>(R.id.buttonSignIn)
        val inputEmail = findViewById<EditText>(R.id.inputEmail)
        val inputPassword = findViewById<EditText>(R.id.inputPassword)
        val layoutEmail = findViewById<TextInputLayout>(R.id.layoutEmail)
        val layoutPassword = findViewById<TextInputLayout>(R.id.layoutPassword)

        buttonSignIn.setOnClickListener {
            val email = inputEmail.text.toString().trim()
            val password = inputPassword.text.toString()

            layoutEmail.error = null
            layoutPassword.error = null

            if (email.isEmpty()) {
                layoutEmail.error = "Email tidak boleh kosong!"
                return@setOnClickListener
            }

            if (password.isEmpty()) {
                layoutPassword.error = "Password tidak boleh kosong"
                return@setOnClickListener
            }

            val service = ServiceBuilder.buildService(RestApi::class.java)
            val infoLogin = LoginRequest(email, password)

            service.loginUser(infoLogin).enqueue(object : Callback<BaseResponse<LoginResponse>> {
                override fun onResponse(
                    call: Call<BaseResponse<LoginResponse>>,
                    response: Response<BaseResponse<LoginResponse>>
                ) {
                    Log.d("LOGIN", "Response code: ${response.code()}")
                    Log.d("LOGIN", "Response body: ${response.body()}")
                    Log.d("LOGIN", "Error body: ${response.errorBody()?.string()}")
                    val body = response.body()

                    Log.d("LOGIN", "Status: ${body?.status}")
                    Log.d("LOGIN", "Data: ${body?.data}")

                    // Logika sukses/gagal di sini
                    if(response.isSuccessful && body != null && body.data != null ){
                        val loginData = body.data

                        loginData?.let { data ->
                            val token = data.token
                            val fullname = data.user.fullName
                            val userId = data.user.id
                            SharedDataManager.get().edit().apply {
                                putString("access_token", token)
                                putString("fullname", fullname)
                                putString("userId", userId.toString())
                                apply()
                            }

                            Toast.makeText(this@LoginActivity, "Selamat Datang!", Toast.LENGTH_SHORT).show()

                            // TODO: GANTI JADI HOME NANTI
                            val intent = Intent(this@LoginActivity, MainActivity::class.java)
                            startActivity(intent)
                            finish()
                        }
                    }
                    else{
                        layoutPassword.error = "Password atau Email anda Salah"
                    }
                }

                override fun onFailure(call: Call<BaseResponse<LoginResponse>>, t: Throwable) {
                    Log.e("LOGIN", "Gagal: ${t.message}")
                    Log.e("LOGIN", "Cause: ${t.cause}")
                    Toast.makeText(this@LoginActivity, "Gagal Menyambungkan ke Server, silahkan cek koneksi internet anda", Toast.LENGTH_LONG).show()
                }
            })
        }
    }
}