package com.example.myapplication


import android.app.Activity
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.fragment.app.Fragment
import kotlin.math.abs
import android.graphics.Color

private val materialPalette = listOf(
    "#FF5733", "#33A1FF", "#28B463", "#AF7AC5", "#F1C40F",
    "#E67E22", "#E74C3C", "#1ABC9C", "#2ECC71", "#3498DB",
    "#9B59B6", "#34495E", "#16A085", "#27AE60", "#2980B9",
    "#8E44AD", "#F39C12", "#D35400", "#C0392B", "#7F8C8D"
).map { Color.parseColor(it) }

fun getColorByIndex(id: Int): Int {
    return materialPalette[abs(id) % materialPalette.size]
}

private fun performLogout(context: Context) {
    SharedDataManager.get().edit().apply {
        clear()
        apply()
    }

    Toast.makeText(context, "Sesi habis, silakan login kembali", Toast.LENGTH_SHORT).show()

    val intent = Intent(context, LoginActivity::class.java)
    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
    context.startActivity(intent)
}

fun Fragment.handleSessionExpired() {
    activity?.let {
        performLogout(it)
        it.finish()
    }
}

fun Activity.handleSessionExpired() {
    performLogout(this)
    this.finish()
}