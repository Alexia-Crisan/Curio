package com.example.curio.data.translate

interface LanguageDetector {
    suspend fun detect(text: String): String?
    fun close() {}
}
