package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MainActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_nav)
        findViewById<FloatingActionButton>(R.id.fab_add).setOnClickListener {
            val intent = Intent(this, CreateFamilyActivity::class.java)
            startActivity(intent)
        }


        val prefs = SharedDataManager.get()
        val token = prefs.getString("access_token", null)
        if (savedInstanceState == null) {
            if (!token.isNullOrEmpty()) {
                loadFragment(HomeFragment())
            }
            else {
                val intent = Intent(this, LoginActivity::class.java)
                startActivity(intent)
                finish()
            }
        }

        bottomNav.setOnItemSelectedListener { item ->
            if (item.itemId == bottomNav.selectedItemId) return@setOnItemSelectedListener false
            when (item.itemId) {
                R.id.nav_home -> {
                    loadFragment(HomeFragment())
                    true
                }
//                R.id.nav_map -> {
//                    loadFragment(MapFragment())
//                    true
//                }
                R.id.nav_families -> {
                    loadFragment(FamiliesFragment())
                    true
                }
                else -> false
            }
        }
    }

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainerView, fragment)
            .commit()
    }
//        val tombolKlik = findViewById<Button>(R.id.button2)
//        val teksJudul = findViewById<TextView>(R.id.textView)

//        tombolKlik.setOnClickListener {
//            teksJudul.text = "Tombol Berhasil Diklik!"
//
//
//            // val intent = Intent(this, HalamanBaruActivity::class.java)
//            // startActivity(intent)
//        }

}