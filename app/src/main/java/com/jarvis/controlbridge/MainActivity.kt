package com.jarvis.controlbridge

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import java.security.SecureRandom

class MainActivity : Activity() {
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences(PREFS, MODE_PRIVATE)
        var token = prefs.getString(TOKEN_KEY, null)
        if (token.isNullOrBlank()) {
            token = newPairingToken()
            prefs.edit().putString(TOKEN_KEY, token).apply()
        }

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 36, 28, 36)
        }
        val title = TextView(this).apply {
            text = "JARVIS Control Bridge"
            textSize = 26f
            gravity = Gravity.CENTER
        }
        val info = TextView(this).apply {
            text = "Pairing token (keep private):"
            textSize = 15f
            gravity = Gravity.CENTER
            setPadding(0, 24, 0, 8)
        }
        val tokenView = TextView(this).apply {
            text = token
            textSize = 18f
            gravity = Gravity.CENTER
            setTextIsSelectable(true)
            setPadding(8, 12, 8, 12)
        }
        status = TextView(this).apply {
            text = "Bridge stopped. Accessibility permission is required for screen actions."
            textSize = 14f
            gravity = Gravity.CENTER
            setPadding(0, 16, 0, 16)
        }
        val accessibility = Button(this).apply {
            text = "Enable screen-control permission"
            setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        }
        val start = Button(this).apply {
            text = "Start secure local bridge"
            setOnClickListener {
                startForegroundService(Intent(this@MainActivity, BridgeForegroundService::class.java))
                status.text = "Bridge starting on 127.0.0.1:${BridgeServer.PORT}. Keep token private."
            }
        }
        val stop = Button(this).apply {
            text = "Stop bridge"
            setOnClickListener {
                stopService(Intent(this@MainActivity, BridgeForegroundService::class.java))
                status.text = "Bridge stopped."
            }
        }
        layout.addView(title)
        layout.addView(info)
        layout.addView(tokenView)
        layout.addView(status)
        layout.addView(accessibility)
        layout.addView(start)
        layout.addView(stop)
        setContentView(layout)
    }

    private fun newPairingToken(): String {
        val bytes = ByteArray(24)
        SecureRandom().nextBytes(bytes)
        return bytes.joinToString("") { "%02x".format(it) }
    }

    companion object {
        const val PREFS = "jarvis_bridge_private"
        const val TOKEN_KEY = "pairing_token"
    }
}
