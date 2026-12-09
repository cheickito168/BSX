package com.bsx.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SkinRulesTest {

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
    fun acceptsOnlySupportedRasterImageTypes() {
        assertTrue(SkinRules.isSupportedImageMimeType("image/jpeg"))
        assertTrue(SkinRules.isSupportedImageMimeType("image/png"))
        assertTrue(SkinRules.isSupportedImageMimeType("image/webp"))
        assertFalse(SkinRules.isSupportedImageMimeType("image/svg+xml"))
        assertFalse(SkinRules.isSupportedImageMimeType("text/plain"))
        assertFalse(SkinRules.isSupportedImageMimeType(null))
    }
}