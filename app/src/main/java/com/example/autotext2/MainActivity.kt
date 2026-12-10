package com.example.autotext2

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {

    private lateinit var statusText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        statusText = TextView(this).apply {
            textSize = 18f
            setPadding(32, 32, 32, 32)
        }

        val btn = Button(this).apply {
            text = "Sokafy ny Accessibility"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        }

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 64, 32, 32)
            addView(statusText)
            addView(btn)
        }
        setContentView(layout)
    }

    override fun onResume() {
        super.onResume()
        statusText.text = TextClickService.lastStatus
    }
}
