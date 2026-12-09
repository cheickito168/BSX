package com.bsx.app

import android.content.Context
import android.content.SharedPreferences
import android.graphics.Color
import android.text.InputType
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Switch
import android.widget.TextView

class LocalCosmeticPanel(
    context: Context,
    private val preferences: SharedPreferences,
    private val setNative: (Int, Boolean, String) -> Boolean,
    private val getNative: (Int) -> String
) : LinearLayout(context) {

    private data class Slot(
        val index: Int,
        val title: String,
        val enabledKey: String,
        val assetKey: String
    )

    private val slots = listOf(
        Slot(0, "Personnage", "native_slot_0_enabled", "native_slot_0_asset"),
        Slot(1, "Accessoire dorsal", "native_slot_1_enabled", "native_slot_1_asset"),
        Slot(2, "Arme de mêlée", "native_slot_2_enabled", "native_slot_2_asset")
    )

    private val status = TextView(context)

    init {
        orientation = VERTICAL
        setPadding(dp(12), dp(12), dp(12), dp(12))
        setBackgroundColor(Color.rgb(27, 27, 34))

        addView(text("GESTIONNAIRE COSMÉTIQUE LOCAL", 14f, 0xFFFF6A00.toInt(), true))
        addView(text(
            "Configuration interne à BSX. Ces identifiants ne modifient pas les ressources de Blood Strike.",
            12f,
            0xFFAAAAB4.toInt()
        ))

        slots.forEach { slot -> addSlot(slot) }

        val reload = Button(context).apply {
            text = "RECHARGER LA CONFIGURATION"
            isAllCaps = false
            setOnClickListener { reloadConfiguration() }
        }
        addView(reload, matchWidth())

        status.setTextColor(Color.LTGRAY)
        status.textSize = 11f
        addView(status, matchWidth())

        reloadConfiguration()
    }

    private fun addSlot(slot: Slot) {
        addView(text(slot.title, 13f, Color.WHITE, true))

        val assetId = EditText(context).apply {
            hint = "Identifiant local (ex. bsx_character_001)"
            setSingleLine(true)
            inputType = InputType.TYPE_CLASS_TEXT
            setText(preferences.getString(slot.assetKey, "").orEmpty())
        }
        addView(assetId, matchWidth())

        val enabled = Switch(context).apply {
            text = "Activer dans BSX"
            isChecked = preferences.getBoolean(slot.enabledKey, false)
        }
        addView(enabled, matchWidth())

        val apply = Button(context).apply {
            text = "APPLIQUER"
            isAllCaps = false
            setOnClickListener {
                val id = assetId.text.toString().trim()
                val active = enabled.isChecked
                if (setNative(slot.index, active, id)) {
                    preferences.edit()
                        .putBoolean(slot.enabledKey, active)
                        .putString(slot.assetKey, id)
                        .apply()
                    status.text = slot.title + " : " + getNative(slot.index)
                } else {
                    status.text = "Configuration refusée : identifiant vide, trop long ou invalide."
                }
            }
        }
        addView(apply, matchWidth())
    }

    private fun reloadConfiguration() {
        val lines = mutableListOf<String>()
        slots.forEach { slot ->
            val enabled = preferences.getBoolean(slot.enabledKey, false)
            val assetId = preferences.getString(slot.assetKey, "").orEmpty()
            val accepted = setNative(slot.index, enabled, assetId)
            lines += slot.title + " : " +
                if (accepted) getNative(slot.index) else "configuration invalide"
        }
        status.text = lines.joinToString("\n")
    }

    private fun text(
        value: String,
        size: Float,
        color: Int,
        bold: Boolean = false
    ) = TextView(context).apply {
        text = value
        textSize = size
        setTextColor(color)
        if (bold) setTypeface(typeface, android.graphics.Typeface.BOLD)
    }

    private fun matchWidth() = LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.WRAP_CONTENT
    )

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()
}
