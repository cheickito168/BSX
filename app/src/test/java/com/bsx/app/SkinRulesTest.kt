package com.bsx.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SkinRulesTest {

    @Test
    fun identifiesBloodStrikeByVisibleAppLabel() {
        assertTrue(GameAppMatcher.isBloodStrike("Blood Strike"))
        assertTrue(GameAppMatcher.isBloodStrike("  BLOOD STRIKE  "))
        assertFalse(GameAppMatcher.isBloodStrike("Blood Strike Tools"))
        assertFalse(GameAppMatcher.isBloodStrike("Other Game"))
        assertFalse(GameAppMatcher.isBloodStrike(null))
    }

    @Test
    fun normalizeNameTrimsAndCollapsesWhitespace() {
        assertEquals("Urban Phantom", SkinRules.normalizeName("  Urban   Phantom  "))
    }

    @Test
    fun normalizeNameRejectsBlankInput() {
        assertNull(SkinRules.normalizeName("   \n  "))
    }

    @Test
    fun normalizeNameLimitsLengthToFortyCharacters() {
        assertEquals(40, SkinRules.normalizeName("A".repeat(50))?.length)
    }

    @Test
    fun rejectsImageFileNamesThatCouldEscapePrivateDirectory() {
        val id = "123e4567-e89b-12d3-a456-426614174000"
        assertTrue(SkinRules.isSafeImageFileName(id, "$id.img"))
        assertFalse(SkinRules.isSafeImageFileName(id, "../outside.img"))
        assertFalse(SkinRules.isSafeImageFileName(id, "other.img"))
        assertFalse(SkinRules.isSafeImageFileName("invalid", "invalid.img"))
    }

    @Test
    fun catalogueContainsTheFourAdditionalCosmeticCategories() {
        val categories = SkinCatalog.items.map { it.category }.toSet()
        assertTrue(categories.containsAll(setOf("Exécution", "Emote", "Parachute", "Playpal")))
        assertTrue(SkinCatalog.items.any { it.name == "Parachute - Ken Kaneki" && it.status == "Actif au 9 déc. 2026" })
        assertTrue(SkinCatalog.items.any { it.name == "Playpal - Meow" && it.status == "Permanent" })
    }

    @Test
    fun selectingCatalogueItemReplacesOnlyItsCategorySelection() {
        val weapon = CosmeticCatalogItem("Arme", "M4A1 - Half-Kakuja", "Rare", "Tokyo Ghoul", "4–31 déc. 2026", "Actif")
        val emote = CosmeticCatalogItem("Emote", "Color Splash Moment", "Légendaire", "Pass", "Nov. 2026", "Actif")
        val current = mapOf("Arme" to "SCAR - Encore", "Emote" to "Old Emote")

        val updated = LoadoutRules.select(current, weapon)
        val updatedAgain = LoadoutRules.select(updated, emote)

        assertEquals("M4A1 - Half-Kakuja", updatedAgain["Arme"])
        assertEquals("Color Splash Moment", updatedAgain["Emote"])
        assertEquals("SCAR - Encore", current["Arme"])
    }

    @Test
    fun identifiesTheSelectedItemWithinItsCategory() {
        val item = CosmeticCatalogItem("Arme", "M4A1 - Half-Kakuja", "Rare", "Tokyo Ghoul", "4–31 déc. 2026", "Actif")
        assertTrue(LoadoutRules.isSelected(mapOf("Arme" to item.name), item))
        assertFalse(LoadoutRules.isSelected(mapOf("Emote" to item.name), item))
    }

    @Test
    fun acceptsOnlySupportedRasterImageTypes() {
        assertTrue(SkinRules.isSupportedImageMimeType("image/jpeg"))
        assertTrue(SkinRules.isSupportedImageMimeType("image/png"))
        assertTrue(SkinRules.isSupportedImageMimeType("image/webp"))
        assertFalse(SkinRules.isSupportedImageMimeType("image/svg+xml"))
        assertFalse(SkinRules.isSupportedImageMimeType("text/plain"))
        assertFalse(SkinRules.isSupportedImageMimeType(null))
    }
}