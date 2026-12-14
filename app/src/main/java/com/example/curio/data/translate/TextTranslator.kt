package com.example.curio.data.translate

interface TextTranslator {
    suspend fun translate(text: String, from: String, to: String): String
    suspend fun isModelReady(from: String, to: String): Boolean
    fun close() {}
}
