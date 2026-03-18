package com.example.explainmylife.data.repository

import android.graphics.Bitmap
import com.example.explainmylife.data.model.ExplainResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ExplainRepository(
    private val ocrService: OcrService,
    private val aiService: AiService
) {
    suspend fun processImage(bitmap: Bitmap): Result<ExplainResult> = withContext(Dispatchers.IO) {
        // Step 1: Extract text via OCR
        val ocrResult = ocrService.extractText(bitmap)
        if (ocrResult.isFailure) {
            return@withContext Result.failure(ocrResult.exceptionOrNull() ?: Exception("OCR failed"))
        }

        val extractedText = ocrResult.getOrNull()
            ?: return@withContext Result.failure(Exception("No text extracted"))

        if (extractedText.isBlank()) {
            return@withContext Result.failure(Exception("No text found in image"))
        }

        // Step 2: Analyze with AI
        aiService.analyzeDocument(extractedText)
    }

    suspend fun processPdf(pdfBytes: ByteArray): Result<ExplainResult> = withContext(Dispatchers.IO) {
        // Step 1: Extract text from PDF via OCR
        val ocrResult = ocrService.extractTextFromPdf(pdfBytes)
        if (ocrResult.isFailure) {
            return@withContext Result.failure(ocrResult.exceptionOrNull() ?: Exception("PDF OCR failed"))
        }

        val extractedText = ocrResult.getOrNull()
            ?: return@withContext Result.failure(Exception("No text extracted from PDF"))

        if (extractedText.isBlank()) {
            return@withContext Result.failure(Exception("No text found in PDF"))
        }

        // Step 2: Analyze with AI
        aiService.analyzeDocument(extractedText)
    }
}
