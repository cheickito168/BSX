package com.bsx.app

import org.junit.Assert.assertTrue
import org.junit.Test

class BuildConfigTest {
    @Test
    fun applicationPackageUsesBsxNamespace() {
        assertTrue(BuildConfig.APPLICATION_ID.startsWith("com.bsx"))
    }
}
