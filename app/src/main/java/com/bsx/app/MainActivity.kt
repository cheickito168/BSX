package com.bsx.app

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var core: Core

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        core = Core(this)
        window.statusBarColor = Color.rgb(16, 16, 18)
        window.navigationBarColor = Color.rgb(16, 16, 18)

        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(28), dp(24), dp(24))
            setBackgroundColor(Color.rgb(16, 16, 18))
        }
        val scroll = ScrollView(this).apply { addView(page) }

        page.addView(label("BSX", 34f, Color.WHITE, true))
        page.addView(label("ANDROID TOOLKIT", 12f, ORANGE, true).also {
            it.setPadding(0, dp(4), 0, dp(24))
        })
        page.addView(card("APPLICATION", "Interface Android native · Kotlin", "Prête"))
        page.addView(card("MODULE NATIF", "Compilation CMake · Android NDK", nativeStatus()))
        page.addView(card("PRÉFÉRENCES", "Stockage local sur cet appareil",
            if (core.diagnosticsEnabled) "Diagnostics activés" else "Diagnostics désactivés"))
        page.addView(label("PÉRIMÈTRE", 13f, ORANGE, true).also {
            it.setPadding(0, dp(24), 0, dp(8))
        })
        page.addView(label(
            "BSX fonctionne comme une application autonome. Le module natif fournit uniquement un diagnostic JNI ; il ne lit ni ne modifie les autres applications, leurs processus ou leurs communications.",
            14f, Color.rgb(205, 205, 210), false
        ))
        page.addView(label("Version 1.1 · build de développement", 12f, Color.GRAY, false).also {
            it.setPadding(0, dp(28), 0, 0)
        })
        setContentView(scroll)
    }

    private fun nativeStatus(): String = try {
        NativeDiagnostics.buildInfo()
    } catch (error: UnsatisfiedLinkError) {
        "Module natif indisponible"
    }

    private fun card(title: String, detail: String, status: String): View {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(16), dp(18), dp(16))
            background = GradientDrawable().apply {
                setColor(Color.rgb(31, 31, 35))
                cornerRadius = dp(16).toFloat()
            }
        }
        box.addView(label(title, 12f, ORANGE, true))
        box.addView(label(detail, 15f, Color.WHITE, false).also {
            it.setPadding(0, dp(8), 0, 0)
        })
        box.addView(label(status, 12f, Color.rgb(180, 180, 185), false).also {
            it.setPadding(0, dp(8), 0, 0)
        })
        box.layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { bottomMargin = dp(12) }
        return box
    }

    private fun label(text: String, size: Float, color: Int, bold: Boolean): TextView =
        TextView(this).apply {
            this.text = text
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(typeface, Typeface.BOLD)
            gravity = Gravity.START
        }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    companion object {
        private val ORANGE = Color.rgb(255, 126, 38)
    }
}
