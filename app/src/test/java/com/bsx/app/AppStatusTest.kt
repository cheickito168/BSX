package com.bsx.app

import org.junit.Assert.assertEquals
import org.junit.Test

class AppStatusTest {
    @Test
    fun descriptionStatesLocalOnlyScope() {
        assertEquals(
            "Interface locale prête. Aucune interaction avec les autres applications.",
            AppStatus.description
        )
    }
}