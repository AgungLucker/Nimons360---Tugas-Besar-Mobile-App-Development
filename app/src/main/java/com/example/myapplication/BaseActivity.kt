package com.example.myapplication

import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.Window
import androidx.appcompat.app.AppCompatActivity

abstract class BaseActivity : AppCompatActivity() {

    private lateinit var networkConnectivityObserver: NetworkConnectivityObserver
    private var internetDisconnectedDialog: Dialog? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        networkConnectivityObserver = NetworkConnectivityObserver(this)

        setupInternetDisconnectedDialog()
    }

    private fun setupInternetDisconnectedDialog() {
        internetDisconnectedDialog = Dialog(this).apply {
            requestWindowFeature(Window.FEATURE_NO_TITLE)
            setContentView(R.layout.dialog_internet_disconnected)
            window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            setCancelable(false)
        }
    }

    protected fun isConnected(): Boolean {
        return networkConnectivityObserver.isCurrentlyConnected()
    }

    override fun onStart() {
        super.onStart()
        networkConnectivityObserver.startObserving(object : NetworkConnectivityObserver.NetworkStatusListener {
            override fun onStatusChanged(isAvailable: Boolean) {
                runOnUiThread {
                    if (isAvailable) {
                        internetDisconnectedDialog?.dismiss()
                    } else {
                        if (internetDisconnectedDialog?.isShowing == false) {
                            internetDisconnectedDialog?.show()
                        }
                    }
                }
            }
        })
    }

    override fun onStop() {
        super.onStop()
        networkConnectivityObserver.stopObserving()
        internetDisconnectedDialog?.dismiss()
    }

    override fun onDestroy() {
        super.onDestroy()
        internetDisconnectedDialog = null
    }
}