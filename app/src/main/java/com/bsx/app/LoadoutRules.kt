package com.bsx.app

object LoadoutRules {
    fun select(
        current: Map<String, String>,
        item: CosmeticCatalogItem
    ): Map<String, String> = current.toMutableMap().apply {
        this[item.category] = item.name
    }.toMap()

    fun isSelected(
        selectedByCategory: Map<String, String>,
        item: CosmeticCatalogItem
    ): Boolean = selectedByCategory[item.category] == item.name
}
