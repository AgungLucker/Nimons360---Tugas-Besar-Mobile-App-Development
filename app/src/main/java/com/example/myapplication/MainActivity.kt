package com.example.myapplication

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.widget.Button
import android.widget.TextView

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        val tombolKlik = findViewById<Button>(R.id.button2)
        val teksJudul = findViewById<TextView>(R.id.textView)

        tombolKlik.setOnClickListener {
            teksJudul.text = "Tombol Berhasil Diklik!"

            // Atau pindah halaman (Intent) seperti yang kita bahas tadi
            // val intent = Intent(this, HalamanBaruActivity::class.java)
            // startActivity(intent)
        }
    }
}