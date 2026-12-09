package com.bsx.app

import android.content.Context

class SkinEngine(context: Context) {
    private val prefs = context.getSharedPreferences("bsx_skin_loadout", Context.MODE_PRIVATE)

    fun equip(asset: SkinAsset): Boolean {
        if (SkinCatalog.find(asset.id) == null) return false
        prefs.edit().putString(key(asset.category), asset.id).apply()
        return true
    }

    fun equipped(category: SkinCategory): SkinAsset? =
        prefs.getString(key(category), null)?.let(SkinCatalog::find)

    fun clear(category: SkinCategory) {
        prefs.edit().remove(key(category)).apply()
    }

    private fun key(category: SkinCategory): String = when (category) {
        SkinCategory.WEAPON -> "weapon"
        SkinCategory.CHARACTER -> "character"
    }
}
