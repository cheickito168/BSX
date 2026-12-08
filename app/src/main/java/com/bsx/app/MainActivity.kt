package com.bsx.app

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(32, 32, 32, 32)
        }

        val title = TextView(this).apply {
            text = "BSX"
            textSize = 32f
            gravity = Gravity.CENTER
        }

        val status = TextView(this).apply {
            text = "Application Android prête.\n\nCette version de base fournit uniquement une interface locale et un processus de compilation APK."
            textSize = 16f
            gravity = Gravity.CENTER
            setPadding(0, 24, 0, 0)
        }

        container.addView(title)
        container.addView(status)
        setContentView(container)
    }
}
