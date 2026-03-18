package com.example.explainmylife.data.services

import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import com.example.explainmylife.data.repository.OcrService
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import java.io.ByteArrayInputStream
import java.io.File
import java.io.FileOutputStream
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class OcrServiceImpl : OcrService {

    private val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

    override suspend fun extractText(bitmap: Bitmap): Result<String> = suspendCancellableCoroutine { continuation ->
        val image = InputImage.fromBitmap(bitmap, 0)

        recognizer.process(image)
            .addOnSuccessListener { visionText ->
                val text = visionText.text.trim()
                if (text.isNotEmpty()) {
                    continuation.resume(Result.success(text))
                } else {
                    continuation.resume(Result.failure(Exception("No text detected")))
                }
            }
            .addOnFailureListener { e ->
                continuation.resume(Result.failure(e))
            }
    }

    override suspend fun extractTextFromPdf(pdfBytes: ByteArray): Result<String> = suspendCancellableCoroutine { continuation ->
        try {
            // Create a temporary file for the PDF
            val tempFile = File.createTempFile("pdf_temp", ".pdf")
            ByteArrayInputStream(pdfBytes).use { input ->
                FileOutputStream(tempFile).use { output ->
                    input.copyTo(output)
                }
            }

            val parcelFileDescriptor = ParcelFileDescriptor.open(tempFile, ParcelFileDescriptor.MODE_READ_ONLY)
            val pdfRenderer = PdfRenderer(parcelFileDescriptor)

            val totalPages = pdfRenderer.pageCount
            val fullText = StringBuilder()

            // Process each page
            for (pageIndex in 0 until totalPages) {
                val page = pdfRenderer.openPage(pageIndex)

                // Create bitmap for the page
                val bitmap = Bitmap.createBitmap(
                    page.width,
                    page.height,
                    Bitmap.Config.ARGB_8888
                )

                // Render the page to bitmap
                page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)

                // Process with OCR
                val image = InputImage.fromBitmap(bitmap, 0)

                recognizer.process(image)
                    .addOnSuccessListener { visionText ->
                        fullText.append(visionText.text)
                        if (pageIndex < totalPages - 1) {
                            fullText.append("\n\n--- Page ${pageIndex + 2} ---\n\n")
                        }
                        bitmap.recycle()
                        page.close()

                        if (pageIndex == totalPages - 1) {
                            continuation.resume(Result.success(fullText.toString().trim()))
                        }
                    }
                    .addOnFailureListener { e ->
                        page.close()
                        pdfRenderer.close()
                        parcelFileDescriptor.close()
                        tempFile.delete()
                        continuation.resumeWithException(e)
                    }
            }

            pdfRenderer.close()
            parcelFileDescriptor.close()
            tempFile.delete()

        } catch (e: Exception) {
            continuation.resume(Result.failure(e))
        }
    }
}
