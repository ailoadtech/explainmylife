package com.example.explainmylife.data.repository

import android.graphics.Bitmap
import com.example.explainmylife.data.model.DocumentType

interface OcrService {
    suspend fun extractText(bitmap: Bitmap): Result<String>
    suspend fun extractTextFromPdf(pdfBytes: ByteArray): Result<String>
}
