package com.example.explainmylife.data.services

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ChatCompletionRequest(
    val model: String,
    val messages: List<Message>,
    val temperature: Double = 0.3,
    val maxTokens: Int = 1024
) {
    @Serializable
    data class Message(
        val role: String,
        val content: String
    )
}

@Serializable
data class ChatCompletionResponse(
    @SerialName("choices")
    val choices: List<Choice>? = null,
    @SerialName("error")
    val error: ErrorResponse? = null
) {
    @Serializable
    data class Choice(
        @SerialName("message")
        val message: Message? = null
    ) {
        @Serializable
        data class Message(
            val content: String? = null
        )
    }

    @Serializable
    data class ErrorResponse(
        val message: String,
        val code: String? = null
    )
}
