package com.bsx.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SkinCatalogTest {
    @Test fun catalogIdsAreUnique() {
        val ids = SkinCatalog.all.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
    }

    @Test fun categoryFilterReturnsOnlyMatchingAssets() {
        assertTrue(SkinCatalog.byCategory(SkinCategory.WEAPON).all { it.category == SkinCategory.WEAPON })
        assertTrue(SkinCatalog.byCategory(SkinCategory.CHARACTER).all { it.category == SkinCategory.CHARACTER })
    }

    @Test fun lookupReturnsNullForUnknownId() {
        assertNull(SkinCatalog.find("not-a-skin"))
    }

    @Test fun demoCatalogContainsWeaponAndCharacterAssets() {
        assertFalse(SkinCatalog.byCategory(SkinCategory.WEAPON).isEmpty())
        assertFalse(SkinCatalog.byCategory(SkinCategory.CHARACTER).isEmpty())
    }
}
