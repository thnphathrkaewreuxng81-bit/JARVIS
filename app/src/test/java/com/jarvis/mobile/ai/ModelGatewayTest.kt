package com.jarvis.mobile.ai

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.fail
import org.junit.Test

class ModelGatewayTest {
    private class FakeProvider : ModelProvider {
        override val providerId: String = "fake"
        var lastRequest: ModelRequest? = null

        override suspend fun generate(request: ModelRequest): ModelResponse {
            lastRequest = request
            return ModelResponse("ทดสอบสำเร็จ", providerId, "fake-model")
        }
    }

    @Test
    fun sendsUserTextToConfiguredProvider() {
        runBlocking {
            val provider = FakeProvider()
            val response = ModelGateway(provider).reply(emptyList(), "สวัสดี")
            assertEquals("ทดสอบสำเร็จ", response.text)
            assertEquals("สวัสดี", provider.lastRequest?.messages?.last()?.content)
        }
    }

    @Test
    fun rejectsBlankUserText() {
        runBlocking {
            try {
                ModelGateway(FakeProvider()).reply(emptyList(), "   ")
                fail("Expected blank input to be rejected")
            } catch (_: IllegalArgumentException) {
                // Expected.
            }
        }
    }

    @Test
    fun rejectsOversizedUserText() {
        runBlocking {
            try {
                ModelGateway(FakeProvider()).reply(emptyList(), "ก".repeat(12_001))
                fail("Expected oversized input to be rejected")
            } catch (_: IllegalArgumentException) {
                // Expected.
            }
        }
    }

    @Test
    fun reportsMissingProviderClearly() {
        runBlocking {
            try {
                ModelGateway(null).reply(emptyList(), "สวัสดี")
                fail("Expected missing provider to be reported")
            } catch (_: ModelNotConfiguredException) {
                // Expected.
            }
        }
    }
}
