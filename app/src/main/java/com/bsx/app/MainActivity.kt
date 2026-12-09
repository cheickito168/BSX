package com.bsx.app

import android.os.Bundle
import android.widget.Button
import android.widget.SeekBar
import android.widget.TextView
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    external fun toggleAutoAim(enable: Boolean)
    external fun toggleSeeThrough(enable: Boolean)
    external fun setAimFOV(fov: Int)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16, 16, 16, 16)
        }

        // Titre discret
        val title = TextView(this).apply { 
            text = "BSX Assistant v1.0"
            textSize = 24f
            gravity = android.view.Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }
        layout.addView(title)

        // Bouton Auto-Aim
        val btnAim = Button(this).apply {
            text = "Activer Auto-Aim"
            setBackgroundColor(android.graphics.Color.parseColor("#4CAF50"))
            setTextColor(android.graphics.Color.WHITE)
            setOnClickListener {
                val currentState = !isAutoAimOn
                toggleAutoAim(currentState)
                text = if (currentState) "Désactiver Auto-Aim" else "Activer Auto-Aim"
                setBackgroundColor(if (currentState) android.graphics.Color.parseColor("#4CAF50") else android.graphics.Color.GRAY)
            }
        }
        layout.addView(btnAim)

        // Bouton See-Through
        val btnWall = Button(this).apply {
            text = "Activer See-Through"
            setBackgroundColor(android.graphics.Color.parseColor("#2196F3"))
            setTextColor(android.graphics.Color.WHITE)
            setOnClickListener {
                toggleSeeThrough(!isSeeThroughOn)
                text = if (!isSeeThroughOn) "Désactiver See-Through" else "Activer See-Through"
            }
        }
        layout.addView(btnWall)

        // Slider FOV
        val seekBar = SeekBar(this).apply {
            max = 180
            progress = 90
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                    setAimFOV(progress)
                }
                override fun onStartTrackingTouch(seekBar: SeekBar?) {}
                override fun onStopTrackingTouch(seekBar: SeekBar?) {}
            })
        }
        layout.addView(seekBar)

        setContentView(layout)
    }

    // Variables d'état locales pour l'UI
    private var isAutoAimOn = false
    private var isSeeThroughOn = false
}
