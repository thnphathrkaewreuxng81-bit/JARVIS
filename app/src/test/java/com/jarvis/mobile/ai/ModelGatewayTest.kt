package com.jarvis.mobile.ai

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class ModelGatewayTest {
    private class FakeProvider : ModelProvider {
        override val providerId = "fake"
        var lastRequest: ModelRequest? = null

        override suspend fun generate(request: ModelRequest): ModelResponse {
            lastRequest = request
            return ModelResponse("ทดสอบสำเร็จ", providerId, "fake-model")
        }
    }

    @Test
    fun sendsUserTextToConfiguredProvider() = runBlocking {
        val provider = FakeProvider()
        val response = ModelGateway(provider).reply(emptyList(), "สวัสดี")

        assertEquals("ทดสอบสำเร็จ", response.text)
        assertEquals("สวัสดี", provider.lastRequest?.messages?.last()?.content)
        assertEquals(ModelMessage.Role.USER, provider.lastRequest?.messages?.last()?.role)
    }

    @Test
    fun rejectsBlankUserText() = runBlocking {
        val gateway = ModelGateway(FakeProvider())
        assertThrows(IllegalArgumentException::class.java) {
            runBlocking { gateway.reply(emptyList(), "   ") }
        }
    }

    @Test
    fun rejectsOversizedUserText() = runBlocking {
        val gateway = ModelGateway(FakeProvider())
        assertThrows(IllegalArgumentException::class.java) {
            runBlocking { gateway.reply(emptyList(), "ก".repeat(12_001)) }
        }
    }

    @Test
    fun reportsMissingProviderClearly() = runBlocking {
        val gateway = ModelGateway(null)
        assertThrows(ModelNotConfiguredException::class.java) {
            runBlocking { gateway.reply(emptyList(), "สวัสดี") }
        }
    }
}
