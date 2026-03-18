package com.example.explainmylife.data.repository

import com.example.explainmylife.data.model.ExplainResult

interface AiService {
    suspend fun analyzeDocument(text: String): Result<ExplainResult>
}
