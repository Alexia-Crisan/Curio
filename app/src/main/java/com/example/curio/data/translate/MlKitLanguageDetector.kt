package com.example.curio.data.translate

import com.google.mlkit.nl.languageid.LanguageIdentification
import kotlinx.coroutines.tasks.await

class MlKitLanguageDetector : LanguageDetector {
    private val client = LanguageIdentification.getClient()

    override suspend fun detect(text: String): String? {
        if (text.isBlank()) return null
        return try {
            val lang = client.identifyLanguage(text).await()
            if (lang == "und" || lang.isBlank()) null else lang
        } catch (e: Exception) {
            null
        }
    }

    override fun close() {
        try {
            client.close()
        } catch (_: Exception) {}
    }
}
