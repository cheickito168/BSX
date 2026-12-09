package com.bsx.app

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    companion object {
        init {
            System.loadLibrary("bsx_core")
        }
    }

    // Déclaration des fonctions natives appelées depuis C++
    external fun toggleAutoAim()
    external fun getVersion(): String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Création de l'interface utilisateur simple
        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(16, 16, 16, 16)

        val title = TextView(this)
        title.text = "BSX Core Cheat"
        title.textSize = 20f
        layout.addView(title)

        val versionText = TextView(this)
        versionText.text = "Version: ${getVersion()}"
        layout.addView(versionText)

        val button = Button(this)
        button.text = "Toggle Auto Aim"
        button.setOnClickListener {
            toggleAutoAim()
        }
        layout.addView(button)

        setContentView(layout)
    }
}
