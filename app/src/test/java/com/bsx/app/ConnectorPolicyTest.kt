package com.bsx.app

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ConnectorPolicyTest {
    @Test fun githubIsTheFirstAvailableConnector() {
        assertTrue(ConnectorCatalog.all().any { it.id == ConnectorId.GITHUB && it.available })
    }

    @Test fun futureConnectorsAreNotReportedAsConnected() {
        assertFalse(ConnectorCatalog.all().filter { it.id != ConnectorId.GITHUB }.any { it.available })
    }

    @Test fun readOperationsCanRunWithoutRepeatedConfirmation() {
        assertFalse(AccessPolicy.requiresConfirmation(ConnectorAction.READ))
    }

    @Test fun writeOperationsNeedAnExplicitGrant() {
        assertTrue(AccessPolicy.requiresConfirmation(ConnectorAction.WRITE))
        assertFalse(AccessPolicy.requiresConfirmation(ConnectorAction.WRITE, writeGrantEnabled = true))
    }

    @Test fun destructiveAndFinancialOperationsAlwaysRequireConfirmation() {
        assertTrue(AccessPolicy.requiresConfirmation(ConnectorAction.DELETE, writeGrantEnabled = true))
        assertTrue(AccessPolicy.requiresConfirmation(ConnectorAction.DEPLOY, writeGrantEnabled = true))
        assertTrue(AccessPolicy.requiresConfirmation(ConnectorAction.SPEND, writeGrantEnabled = true))
    }
}
