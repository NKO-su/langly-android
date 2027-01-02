package com.langly.langly_android.translate.engine

import android.util.Log
import com.google.android.gms.tasks.Task
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.common.model.RemoteModelManager
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.TranslateRemoteModel
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.Translator
import com.google.mlkit.nl.translate.TranslatorOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

private const val TAG = "PhraseTranslator"
private const val DOWNLOAD_TIMEOUT_MS = 90_000L

enum class TranslateDirection { EN_TO_VI, VI_TO_EN }

object PhraseTranslator {

    private val englishToVietnamese by lazy {
        createTranslator(TranslateLanguage.ENGLISH, TranslateLanguage.VIETNAMESE)
    }

    private val vietnameseToEnglish by lazy {
        createTranslator(TranslateLanguage.VIETNAMESE, TranslateLanguage.ENGLISH)
    }

    private fun createTranslator(source: String, target: String): Translator =
        Translation.getClient(
            TranslatorOptions.Builder()
                .setSourceLanguage(source)
                .setTargetLanguage(target)
                .build()
        )

    private val vietnameseModel = TranslateRemoteModel.Builder(TranslateLanguage.VIETNAMESE).build()

    suspend fun isReady(): Boolean {
        val ready = RemoteModelManager.getInstance().isModelDownloaded(vietnameseModel).await()
        Log.d(TAG, "isReady = $ready")
        return ready
    }

    suspend fun download() {
        Log.d(TAG, "download start")
        val finished = withTimeoutOrNull(DOWNLOAD_TIMEOUT_MS) {
            englishToVietnamese.downloadModelIfNeeded(DownloadConditions.Builder().build()).await()
            true
        }
        if (finished == null) {
            Log.e(TAG, "download timed out after $DOWNLOAD_TIMEOUT_MS ms")
            throw IllegalStateException("Model download timed out")
        }
        Log.d(TAG, "download done")
    }

    suspend fun translate(
        text: String,
        direction: TranslateDirection = TranslateDirection.EN_TO_VI
    ): String {
        val translator = when (direction) {
            TranslateDirection.EN_TO_VI -> englishToVietnamese
            TranslateDirection.VI_TO_EN -> vietnameseToEnglish
        }
        return translator.translate(text).await()
    }
}

private suspend fun <T> Task<T>.await(): T = suspendCancellableCoroutine { continuation ->
    addOnSuccessListener { continuation.resume(it) }
    addOnFailureListener { continuation.resumeWithException(it) }
}