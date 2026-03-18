package com.example.explainmylife.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.explainmylife.data.model.DocumentType
import com.example.explainmylife.ui.theme.CategoryBill
import com.example.explainmylife.ui.theme.CategoryLegal
import com.example.explainmylife.ui.theme.CategoryMedical
import com.example.explainmylife.ui.theme.CategoryMusic
import com.example.explainmylife.ui.theme.CategoryOther

@Composable
fun CategoryBadge(
    category: String,
    modifier: Modifier = Modifier
) {
    val documentType = when (category.lowercase()) {
        "rechnung" -> DocumentType.RECHNUNG
        "rechtlich" -> DocumentType.RECHTLICH
        "medizinisch" -> DocumentType.MEDIZINISCH
        "musik" -> DocumentType.MUSIK
        else -> DocumentType.SONSTIGES
    }

    val (displayName, color) = when (documentType) {
        DocumentType.RECHNUNG -> "Rechnung" to CategoryBill
        DocumentType.RECHTLICH -> "Rechtlich" to CategoryLegal
        DocumentType.MEDIZINISCH -> "Medizinisch" to CategoryMedical
        DocumentType.MUSIK -> "Musik" to CategoryMusic
        DocumentType.SONSTIGES -> "Sonstiges" to CategoryOther
    }

    val backgroundColor = color
    val textColor = if (backgroundColor == Color.White || backgroundColor == Color(0xFFFFFBFE)) {
        Color.Black
    } else {
        Color.White
    }

    Text(
        text = displayName,
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(backgroundColor)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        color = textColor,
        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
    )
}
