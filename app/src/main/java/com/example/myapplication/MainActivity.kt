package com.example.myapplication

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

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_nav)
        findViewById<FloatingActionButton>(R.id.fab_add).setOnClickListener {
            Toast.makeText(this, "Berhasil Create Family", Toast.LENGTH_SHORT).show()
//            val intent = Intent(this, CreateFamily::class.java)
//            startActivity(intent)
        }


        if (savedInstanceState == null) {
            loadFragment(HomeFragment())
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
//                R.id.nav_families -> {
//                    loadFragment(FamiliesFragment())
//                    true
//                }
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