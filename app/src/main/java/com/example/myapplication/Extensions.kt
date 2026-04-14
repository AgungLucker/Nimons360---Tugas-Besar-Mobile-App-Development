package com.example.myapplication


import android.app.Activity
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.fragment.app.Fragment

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