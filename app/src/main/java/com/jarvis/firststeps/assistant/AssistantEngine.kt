package com.jarvis.firststeps.assistant

/** Shared contract for local and future remote intelligence providers. */
interface AssistantEngine {
    suspend fun reply(input: AssistantInput, context: List<ChatMessage> = emptyList()): AssistantOutput
}

data class AssistantInput(
    val text: String,
    val source: InputSource = InputSource.TEXT,
    val allowRemoteProcessing: Boolean = false
)

enum class InputSource { TEXT, SPEECH }

data class AssistantOutput(
    val text: String,
    val intent: String = "unknown",
    val actionName: String? = null,
    val requiresConfirmation: Boolean = false,
    val usedRemoteModel: Boolean = false
)

data class ChatMessage(
    val id: String,
    val role: ChatRole,
    val text: String,
    val timestampMillis: Long
)

enum class ChatRole { USER, ASSISTANT, SYSTEM }

/** Offline adapter around deterministic commands. This is intentionally not generative AI. */
class OfflineAssistantEngine : AssistantEngine {
    override suspend fun reply(input: AssistantInput, context: List<ChatMessage>): AssistantOutput {
        val result = AssistantCommandEngine.respond(input.text)
        return AssistantOutput(
            text = result.text,
            intent = result.intent,
            actionName = result.action.name.takeUnless { it == "NONE" },
            requiresConfirmation = result.needsConfirmation,
            usedRemoteModel = false
        )
    }
}
