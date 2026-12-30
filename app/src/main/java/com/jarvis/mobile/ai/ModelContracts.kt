package com.jarvis.mobile.ai

/**
 * Provider-neutral contracts for the JARVIS AI core.
 *
 * This layer deliberately contains no provider SDK, API key, or network code.
 * A provider adapter can be added after its free-tier terms and Android
 * compatibility have been verified.
 */
data class ModelMessage(
    val role: Role,
    val content: String
) {
    enum class Role { SYSTEM, USER, ASSISTANT }
}

data class ModelRequest(
    val messages: List<ModelMessage>,
    val maxOutputTokens: Int = 800,
    val temperature: Double = 0.4
)

data class ModelResponse(
    val text: String,
    val provider: String,
    val model: String
)

interface ModelProvider {
    val providerId: String

    /**
     * Implementations must throw ModelProviderException for transport,
     * authentication, quota, or response-format failures.
     */
    suspend fun generate(request: ModelRequest): ModelResponse
}

open class ModelProviderException(
    message: String,
    cause: Throwable? = null
) : Exception(message, cause)

class ModelNotConfiguredException :
    ModelProviderException("ยังไม่ได้ตั้งค่าผู้ให้บริการ AI")

class ModelGateway(
    private val provider: ModelProvider?
) {
    suspend fun reply(
        history: List<ModelMessage>,
        userText: String
    ): ModelResponse {
        val activeProvider = provider ?: throw ModelNotConfiguredException()
        require(userText.isNotBlank()) { "ข้อความว่างเปล่า" }
        require(userText.length <= MAX_INPUT_CHARS) { "ข้อความยาวเกินกำหนด" }
        require(history.size <= MAX_HISTORY_MESSAGES) { "ประวัติสนทนายาวเกินกำหนด" }

        val safeHistory = history.takeLast(MAX_HISTORY_MESSAGES)
        val messages = safeHistory + ModelMessage(
            role = ModelMessage.Role.USER,
            content = userText
        )
        return activeProvider.generate(
            ModelRequest(messages = messages)
        )
    }

    private companion object {
        const val MAX_INPUT_CHARS = 12_000
        const val MAX_HISTORY_MESSAGES = 20
    }
}
