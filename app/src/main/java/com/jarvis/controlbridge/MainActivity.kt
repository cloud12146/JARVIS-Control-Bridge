package com.jarvis.controlbridge

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(32, 40, 32, 40)
        }
        val title = TextView(this).apply {
            text = "JARVIS Control Bridge"
            textSize = 26f
            gravity = Gravity.CENTER
        }
        val info = TextView(this).apply {
            text = "Step 1: Enable the accessibility service yourself.\n\nStep 2: Start the bridge only when you want to use local screen control.\n\nNo screen actions are active until you enable the service."
            textSize = 16f
            gravity = Gravity.CENTER
            setPadding(0, 24, 0, 24)
        }
        val accessibility = Button(this).apply {
            text = "Open Accessibility Settings"
            setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        }
        val start = Button(this).apply {
            text = "Start local bridge service"
            setOnClickListener { startForegroundService(Intent(this@MainActivity, BridgeForegroundService::class.java)) }
        }
        val stop = Button(this).apply {
            text = "Stop local bridge service"
            setOnClickListener { stopService(Intent(this@MainActivity, BridgeForegroundService::class.java)) }
        }
        layout.addView(title)
        layout.addView(info)
        layout.addView(accessibility)
        layout.addView(start)
        layout.addView(stop)
        setContentView(layout)
    }
}
