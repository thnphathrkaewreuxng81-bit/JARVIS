package com.jarvis.mobile.ai

/**
 * First-stage chat agent. It has no tools and never interprets model text
 * as an Android action.
 */
class ChatAgent(
    private val gateway: ModelGateway
) {
    suspend fun respond(
        userText: String,
        conversation: List<ModelMessage> = emptyList()
    ): ModelResponse {
        val context = listOf(
            ModelMessage(
                role = ModelMessage.Role.SYSTEM,
                content = SYSTEM_INSTRUCTION
            )
        ) + conversation.filter { it.role != ModelMessage.Role.SYSTEM }.takeLast(19)

        return gateway.reply(context, userText)
    }

    private companion object {
        const val SYSTEM_INSTRUCTION =
            "You are JARVIS, a careful Thai-language assistant. " +
            "Answer accurately and concisely. State uncertainty clearly. " +
            "Never claim to have performed actions you have not performed."
    }
}
