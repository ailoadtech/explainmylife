package com.example.explainmylife.data.model

sealed class UiState {
    object Idle : UiState()
    object Loading : UiState()
    data class Success(val result: ExplainResult) : UiState()
    data class Error(val message: String) : UiState()
}
