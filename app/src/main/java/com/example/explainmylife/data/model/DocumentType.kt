package com.example.explainmylife.data.model

enum class DocumentType(val displayName: String, val color: String, val icon: String) {
    RECHNUNG("Rechnung", "#FF9800", "receipt"),
    RECHTLICH("Rechtlich", "#9C27B0", "gavel"),
    MEDIZINISCH("Medizinisch", "#F44336", "medical"),
    MUSIK("Musik", "#2196F3", "music"),
    SONSTIGES("Sonstiges", "#607D8B", "document");
}
