package com.bsx.app

import org.junit.Assert.assertEquals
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

    @Test fun writeOperationsRequireAnExplicitGrant() {
        assertTrue(AccessPolicy.requiresConfirmation(ConnectorAction.WRITE))
    }

    @Test fun destructiveAndFinancialOperationsAlwaysRequireConfirmation() {
        assertTrue(AccessPolicy.requiresConfirmation(ConnectorAction.DELETE))
        assertTrue(AccessPolicy.requiresConfirmation(ConnectorAction.DEPLOY))
        assertTrue(AccessPolicy.requiresConfirmation(ConnectorAction.SPEND))
    }
}
