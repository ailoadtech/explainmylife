package com.example.explainmylife.handlers

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import com.example.explainmylife.utils.FileUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

class FilePickerHandler(private val context: Context) {

    suspend fun loadImageFromUri(uri: Uri): ByteArray? = withContext(Dispatchers.IO) {
        try {
            val contentResolver: ContentResolver = context.contentResolver
            val inputStream = contentResolver.openInputStream(uri) ?: return@withContext null
            val byteArray = inputStream.readBytes()
            inputStream.close()
            byteArray
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun loadPdfFromUri(uri: Uri): ByteArray? = withContext(Dispatchers.IO) {
        try {
            val contentResolver: ContentResolver = context.contentResolver
            val inputStream = contentResolver.openInputStream(uri) ?: return@withContext null
            val byteArray = inputStream.readBytes()
            inputStream.close()
            byteArray
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun getFileExtension(uri: Uri, context: Context): String? {
        val contentResolver = context.contentResolver
        val mimeType = contentResolver.getType(uri)
        return mimeType?.substringAfterLast("/", "")
    }

    fun isPdf(uri: Uri, context: Context): Boolean {
        val extension = getFileExtension(uri, context)
        return extension?.equals("pdf", ignoreCase = true) == true
    }

    fun isImage(uri: Uri, context: Context): Boolean {
        val extension = getFileExtension(uri, context)
        val imageExtensions = listOf("jpg", "jpeg", "png", "gif", "webp")
        return extension?.let { it.lowercase() in imageExtensions } == true
    }
}
