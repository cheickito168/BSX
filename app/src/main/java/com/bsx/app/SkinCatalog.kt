package com.bsx.app

enum class SkinCategory { WEAPON, CHARACTER }

data class SkinAsset(
    val id: String,
    val name: String,
    val category: SkinCategory,
    val accentColor: String,
    val finish: String
)

object SkinCatalog {
    val all = listOf(
        SkinAsset("weapon_crimson", "Crimson", SkinCategory.WEAPON, "#E84A5F", "Gloss"),
        SkinAsset("weapon_phantom", "Phantom", SkinCategory.WEAPON, "#8B7CFF", "Metal"),
        SkinAsset("weapon_arctic", "Arctic", SkinCategory.WEAPON, "#68C8E8", "Frost"),
        SkinAsset("weapon_solar", "Solar", SkinCategory.WEAPON, "#FFB547", "Chrome"),
        SkinAsset("character_shadow", "Shadow", SkinCategory.CHARACTER, "#8B7CFF", "Tactical"),
        SkinAsset("character_viper", "Viper", SkinCategory.CHARACTER, "#62C370", "Carbon"),
        SkinAsset("character_ember", "Ember", SkinCategory.CHARACTER, "#E84A5F", "Combat"),
        SkinAsset("character_arctic", "Arctic", SkinCategory.CHARACTER, "#68C8E8", "Recon")
    )

    fun byCategory(category: SkinCategory): List<SkinAsset> =
        all.filter { it.category == category }

    fun find(id: String): SkinAsset? = all.firstOrNull { it.id == id }
}
