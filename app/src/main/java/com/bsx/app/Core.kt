package com.bsx.app

import android.content.Context

/**
 * Stockage local des préférences d'affichage de BSX.
 * Aucun accès aux données ou processus d'autres applications.
 */
internal class Core(context: Context) {
    private val preferences = context.applicationContext
        .getSharedPreferences("bsx_preferences", Context.MODE_PRIVATE)

    var diagnosticsEnabled: Boolean
        get() = preferences.getBoolean(KEY_DIAGNOSTICS, true)
        set(value) {
            preferences.edit().putBoolean(KEY_DIAGNOSTICS, value).apply()
        }

    companion object {
        private const val KEY_DIAGNOSTICS = "diagnostics_enabled"
    }
}
