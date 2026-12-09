package com.bsx.app

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var profiles: LinearLayout
    private lateinit var nameInput: EditText
    private lateinit var valueInput: EditText
    private lateinit var status: TextView

    private val prefs by lazy { getSharedPreferences("bsx_profiles", MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(16, 16, 18)
        window.navigationBarColor = Color.rgb(16, 16, 18)

        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(24), dp(20), dp(24))
            setBackgroundColor(Color.rgb(16, 16, 18))
        }
        setContentView(ScrollView(this).apply { addView(page) })

        page.addView(label("BSX", 32f, Color.WHITE, true))
        page.addView(label("PROFILS LOCAUX", 12f, Color.rgb(255, 126, 38), true))
        page.addView(label("Enregistre des réglages sur cet appareil.", 13f, Color.LTGRAY, false))

        nameInput = input("Nom du profil")
        valueInput = input("Notes ou réglages")
        page.addView(nameInput)
        page.addView(valueInput)
        page.addView(action("ENREGISTRER LE PROFIL") { saveProfile() })

        status = label("", 12f, Color.rgb(124, 252, 154), false)
        page.addView(status)
        page.addView(label("PROFILS ENREGISTRÉS", 13f, Color.WHITE, true))
        profiles = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        page.addView(profiles)
        refreshProfiles()
    }

    private fun saveProfile() {
        val name = nameInput.text.toString().trim()
        val value = valueInput.text.toString().trim()
        if (name.isEmpty()) {
            status.text = "Saisis un nom de profil."
            return
        }
        prefs.edit().putString(name, value).apply()
        nameInput.text.clear()
        valueInput.text.clear()
        status.text = "Profil enregistré localement."
        refreshProfiles()
    }

    private fun refreshProfiles() {
        profiles.removeAllViews()
        val all = prefs.all.toSortedMap()
        if (all.isEmpty()) {
            profiles.addView(label("Aucun profil enregistré.", 12f, Color.LTGRAY, false))
            return
        }
        all.forEach { (name, raw) ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(12), dp(10), dp(12), dp(10))
                background = GradientDrawable().apply {
                    setColor(Color.rgb(30, 30, 36))
                    cornerRadius = dp(12).toFloat()
                }
                layoutParams = LinearLayout.LayoutParams(-1, -2).apply {
                    bottomMargin = dp(8)
                }
            }
            card.addView(label(name, 15f, Color.WHITE, true))
            card.addView(label(raw?.toString().orEmpty().ifBlank { "Aucune note" }, 12f, Color.LTGRAY, false))
            card.addView(action("SUPPRIMER") {
                prefs.edit().remove(name).apply()
                status.text = "Profil supprimé."
                refreshProfiles()
            })
            profiles.addView(card)
        }
    }

    private fun input(hintText: String) = EditText(this).apply {
        hint = hintText
        setHintTextColor(Color.GRAY)
        setTextColor(Color.WHITE)
        textSize = 14f
        setSingleLine(hintText == "Nom du profil")
    }

    private fun action(textValue: String, onClick: () -> Unit) = Button(this).apply {
        text = textValue
        textSize = 11f
        setTextColor(Color.rgb(255, 126, 38))
        setBackgroundColor(Color.TRANSPARENT)
        setOnClickListener { onClick() }
    }

    private fun label(value: String, size: Float, color: Int, bold: Boolean) =
        TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            gravity = Gravity.START
            if (bold) setTypeface(typeface, Typeface.BOLD)
            setPadding(0, dp(6), 0, dp(6))
        }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
