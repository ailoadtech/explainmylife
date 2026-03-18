package com.example.explainmylife.ui.viewmodel

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.explainmylife.data.model.DocumentType
import com.example.explainmylife.data.model.ExplainResult
import com.example.explainmylife.data.model.UiState
import com.example.explainmylife.data.repository.ExplainRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MainViewModel(
    private val repository: ExplainRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState>(UiState.Idle)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    fun processImage(bitmap: Bitmap) {
        _uiState.value = UiState.Loading
        viewModelScope.launch {
            val result = repository.processImage(bitmap)
            result.fold(
                onSuccess = { explainResult ->
                    _uiState.value = UiState.Success(explainResult)
                },
                onFailure = { error ->
                    _uiState.value = UiState.Error(error.message ?: "Unknown error")
                }
            )
        }
    }

    fun processPdf(pdfBytes: ByteArray) {
        _uiState.value = UiState.Loading
        viewModelScope.launch {
            val result = repository.processPdf(pdfBytes)
            result.fold(
                onSuccess = { explainResult ->
                    _uiState.value = UiState.Success(explainResult)
                },
                onFailure = { error ->
                    _uiState.value = UiState.Error(error.message ?: "Unknown error")
                }
            )
        }
    }

    fun resetState() {
        _uiState.value = UiState.Idle
    }

    fun getCategoryType(category: String): DocumentType {
        return when (category.lowercase()) {
            "rechnung" -> DocumentType.RECHNUNG
            "rechtlich" -> DocumentType.RECHTLICH
            "medizinisch" -> DocumentType.MEDIZINISCH
            "musik" -> DocumentType.MUSIK
            else -> DocumentType.SONSTIGES
        }
    }

    fun formatResultForSharing(result: ExplainResult): String {
        val category = result.category
        val categoryEmoji = getCategoryEmoji(category)
        val bulletPoints = result.summary.joinToString("\n• ")
        val transcription = result.transcription.take(1000) + if (result.transcription.length > 1000) "..." else ""

        return """
            ${categoryEmoji} Dokumentanalyse: $category

            ${if (result.description.isNotBlank()) "Beschreibung:\n${result.description}\n" else ""}
            Wichtige Punkte:
            • $bulletPoints

            Vollständige Transkription:
            $transcription
        """.trimIndent()
    }

    private fun getCategoryEmoji(category: String): String {
        return when (category.lowercase()) {
            "rechnung" -> "💰"
            "rechtlich" -> "⚖️"
            "medizinisch" -> "🏥"
            "musik" -> "🎵"
            else -> "📄"
        }
    }
}
