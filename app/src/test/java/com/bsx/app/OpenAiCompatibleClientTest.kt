package com.bsx.app

import org.junit.Assert.assertThrows
import org.junit.Test

class OpenAiCompatibleClientTest {
    @Test fun rejectsNonHttpsProviderEndpoints() {
        val client = OpenAiCompatibleClient("http://example.com/v1", "key", "model")
        assertThrows(IllegalArgumentException::class.java) {
            client.complete(emptyList())
        }
    }

    @Test fun rejectsMissingApiKeys() {
        val client = OpenAiCompatibleClient("https://example.com/v1", "", "model")
        assertThrows(IllegalArgumentException::class.java) {
            client.complete(emptyList())
        }
    }

    @Test fun rejectsMissingModelNames() {
        val client = OpenAiCompatibleClient("https://example.com/v1", "key", "")
        assertThrows(IllegalArgumentException::class.java) {
            client.complete(emptyList())
        }
    }
}
