package com.example.curio.data.translate

import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.common.model.RemoteModelManager
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.TranslatorOptions
import com.google.mlkit.nl.translate.TranslateRemoteModel
import kotlinx.coroutines.tasks.await

class MlKitTextTranslator : TextTranslator {
    override suspend fun isModelReady(from: String, to: String): Boolean {
        return try {
            val modelManager = RemoteModelManager.getInstance()
            val remoteModel = TranslateRemoteModel.Builder(to).build()
            modelManager.isModelDownloaded(remoteModel).await()
        } catch (_: Exception) {
            false
        }
    }

    override suspend fun translate(text: String, from: String, to: String): String {
        val options = TranslatorOptions.Builder()
            .setSourceLanguage(from)
            .setTargetLanguage(to)
            .build()
        val translator = Translation.getClient(options)
        try {
            val conditions = DownloadConditions.Builder().requireWifi().build()
            translator.downloadModelIfNeeded(conditions).await()
            return translator.translate(text).await()
        } finally {
            translator.close()
        }
    }
}
