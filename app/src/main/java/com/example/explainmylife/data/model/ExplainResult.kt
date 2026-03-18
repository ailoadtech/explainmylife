package com.example.explainmylife.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ExplainResult(
    val category: String,
    val transcription: String,
    val description: String,
    val summary: List<String>,
    @SerialName("confidence")
    val confidence: Float? = null
)
