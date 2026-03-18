package com.example.explainmylife.data.services

import com.example.explainmylife.data.model.ExplainResult
import com.example.explainmylife.data.repository.AiService

class AiServiceImpl : AiService {

    override suspend fun analyzeDocument(text: String): Result<ExplainResult> {
        val category = detectCategory(text)
        val description = generateDescription(text, category)
        val summary = generateSummary(text, category)
        
        return Result.success(
            ExplainResult(
                category = category,
                transcription = text.take(2000),
                description = description,
                summary = summary,
                confidence = 0.85f
            )
        )
    }
    
    private fun detectCategory(text: String): String {
        val lowerText = text.lowercase()
        
        if (lowerText.contains("sheet music") || lowerText.contains("digital download") || 
            lowerText.contains("piano sheet") || lowerText.contains("guitar tab") ||
            lowerText.contains("violin sheet") || lowerText.contains("music score")) {
            return "musik"
        }
        
        val billScore = listOf("invoice", "bill", "payment", "total", "amount due", "$", "receipt", "subtotal", "price", "due date", "balance", "tax", "mehrwertsteuer", "mwst", "rechnung", "betrag", "zahlung", "fällig").count { lowerText.contains(it) }
        val legalScore = listOf("contract", "agreement", "terms", "parties", "whereas", "hereby", "signature", "witness", "hereby agree", "obligations", "vertrag", "vereinbarung", "bedingungen").count { lowerText.contains(it) }
        val medicalScore = listOf("prescription", "patient", "doctor", "medication", "diagnosis", "treatment", "clinic", "hospital", "physician", "pharmacy", "dosage", "medical", "arzt", "rezept", "patient", "medikament", "diagnose", "behandlung").count { lowerText.contains(it) }
        val musicScore = listOf("note", "chord", "verse", "chorus", "tempo", "key of", "bar", "measure", "beat", "rest", "sharp", "flat", "natural", "treble", "bass", "clef", "time signature", "allegro", "adagio", "andante", "largo", "presto", "piano", "forte", "crescendo", "diminuendo", "mp3", "download", "pdf", "digital", "sheet", "noten", "akkord", "musik").count { lowerText.contains(it) }
        
        return when {
            musicScore >= 2 || lowerText.contains("sheet") || lowerText.contains("digital") -> "musik"
            billScore >= 2 -> "rechnung"
            legalScore >= 2 -> "rechtlich"
            medicalScore >= 2 -> "medizinisch"
            else -> "sonstiges"
        }
    }
    
    private fun generateDescription(text: String, category: String): String {
        val lowerText = text.lowercase()
        val lines = text.lines().filter { it.isNotBlank() }.take(3)
        
        return when (category) {
            "rechnung" -> {
                val amount = extractAmount(text)
                val vendor = extractVendor(lines)
                "Dies ist eine Rechnung oder Quittung von $vendor. Das Dokument zeigt einen Betrag von $amount und scheint eine Rechnung für erhaltene Dienstleistungen oder Waren zu sein."
            }
            "rechtlich" -> {
                val parties = extractParties(lines)
                "Dies ist ein rechtliches Dokument, das einen Vertrag oder eine Vereinbarung zwischen $parties enthält. Es legt Bedingungen fest, die eine bestimmte Beziehung oder Transaktion regeln."
            }
            "medizinisch" -> {
                val details = extractMedicalDetails(lowerText)
                "Dies ist ein medizinisches Dokument im Zusammenhang mit der Gesundheitsversorgung. $details Das Dokument enthält medizinische Informationen, die von einem Arzt überprüft werden sollten."
            }
            "musik" -> {
                "Dies scheint eine Partitur oder Noten zu sein. Es enthält notierte musikalische Informationen einschließlich Noten, Akkorden und möglicherweise Texte für ein Lied."
            }
            else -> {
                val firstLine = lines.firstOrNull() ?: "Dokument"
                "Dies ist ein allgemeines Dokument mit aus einem Bild extrahiertem Text. Es scheint $firstLine zu sein und enthält verschiedene Informationen wie Daten, Namen und andere relevante Details."
            }
        }
    }
    
    private fun extractAmount(text: String): String {
        val amountRegex = """\$?\d+[.,]\d{2}""".toRegex()
        val amounts = amountRegex.findAll(text).toList()
        return amounts.lastOrNull()?.value?.replace(",", ".") ?: "verschiedene Beträge"
    }
    
    private fun extractVendor(lines: List<String>): String {
        val vendorLine = lines.firstOrNull { it.length > 3 } ?: "einem Anbieter"
        return vendorLine.take(30).trim()
    }
    
    private fun extractParties(lines: List<String>): String {
        return lines.take(2).joinToString(" und ").take(40).ifEmpty { "mehreren Parteien" }
    }
    
    private fun extractMedicalDetails(text: String): String {
        return when {
            text.contains("rezept") || text.contains("prescription") -> "Es scheint ein Rezept zu sein, das Medikamente und Dosierungen auflistet"
            text.contains("patient") && (text.contains("arzt") || text.contains("doctor")) -> "Es enthält Patienteninformationen und Arztnotizen"
            text.contains("diagnose") || text.contains("diagnosis") -> "Es enthält eine Diagnose und empfohlene Behandlung"
            text.contains("medikament") || text.contains("medication") -> "Es enthält Informationen über Medikamente"
            else -> "Es enthält gesundheitsbezogene Informationen"
        }
    }
    
    private fun generateSummary(text: String, category: String): List<String> {
        val lines = text.lines().filter { it.isNotBlank() && it.length > 10 }
        
        return when (category) {
            "rechnung" -> listOf(
                "Dokumenttyp: Rechnung oder Quittung",
                "Enthält Zahlungsinformationen und Positionen",
                "Kann zur Ausgabenverfolgung oder Buchhaltung verwendet werden",
                "Enthält Anbieter- und Transaktionsdetails",
                "Kann ggf. zur Erstattung eingereicht werden"
            )
            "rechtlich" -> listOf(
                "Rechtlicher Vertrag oder Vereinbarungsdokument",
                "Enthält allgemeine Geschäftsbedingungen",
                "Legt Verpflichtungen der beteiligten Parteien fest",
                "Erfordert möglicherweise eine Unterschrift zur Gültigkeit",
                "Sollte von einem Anwalt überprüft werden"
            )
            "medizinisch" -> listOf(
                "Medizinisches oder gesundheitsbezogenes Dokument",
                "Enthält Gesundheitsinformationen",
                "Kann Verschreibungs- oder Behandlungsdetails enthalten",
                "Persönliche Informationen - vertraulich behandeln",
                "Sollte für Gesundheitsakten aufbewahrt werden"
            )
            "musik" -> listOf(
                "Musikalische Notation oder Noten",
                "Enthält Noten und/oder Akkorde",
                "Kann Liedtext enthalten",
                "Kann für Aufführung oder Übung verwendet werden",
                "Zeigt Tempo und musikalische Struktur an"
            )
            else -> {
                val summaries = lines.take(5).map { it.take(50).trim() + "..." }
                if (summaries.isEmpty()) {
                    listOf("Text aus Dokument extrahiert", "Enthält verschiedene Informationen", "Erfordert möglicherweise weitere Analyse")
                } else {
                    summaries
                }
            }
        }
    }
}