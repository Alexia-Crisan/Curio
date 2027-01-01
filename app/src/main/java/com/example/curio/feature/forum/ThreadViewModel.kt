package com.example.curio.feature.forum

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.curio.R
import com.example.curio.data.translate.LanguageDetector
import com.example.curio.data.translate.TextTranslator
import com.example.curio.domain.AccountRepository
import com.example.curio.domain.ContentIndex
import com.example.curio.domain.ForumException
import com.example.curio.domain.ForumRepository
import com.example.curio.domain.Reply
import com.example.curio.domain.Thread
import com.example.curio.domain.UserProfile
import com.example.curio.ui.current
import com.example.curio.ui.titleFor
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class TranslateStatus { Idle, Downloading, Translating, Translated, Error }

data class TranslationInfo(
    val status: TranslateStatus = TranslateStatus.Idle,
    val translatedText: String? = null,
    val errorMessageRes: Int? = null,
    val showOriginal: Boolean = false,
)

data class ThreadUiState(
    val thread: Thread? = null,
    val replies: List<Reply> = emptyList(),
    val currentUser: UserProfile? = null,
    val themeTitle: String = "",
    val isBusy: Boolean = false,
    val errorMessageRes: Int? = null,
    val detectedLanguages: Map<String, String> = emptyMap(),
    val translations: Map<String, TranslationInfo> = emptyMap(),
)

class ThreadViewModel(
    private val forumRepository: ForumRepository,
    private val accounts: AccountRepository,
    private val languageDetector: LanguageDetector,
    private val textTranslator: TextTranslator,
    private val contentIndex: ContentIndex,
    val threadId: String,
) : ViewModel() {

    val currentUser: StateFlow<UserProfile?> = accounts.currentUser
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val thread: StateFlow<Thread?> = forumRepository.thread(threadId)
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val replies: StateFlow<List<Reply>> = currentUser
        .flatMapLatest { user ->
            forumRepository.replies(threadId, user?.uid.orEmpty())
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val _detectedLanguages = MutableStateFlow<Map<String, String>>(emptyMap())
    private val _translations = MutableStateFlow<Map<String, TranslationInfo>>(emptyMap())
    private val _errorMessageRes = MutableStateFlow<Int?>(null)

    val uiState: StateFlow<ThreadUiState> = combine(
        combine(thread, replies, currentUser) { t, r, user -> Triple(t, r, user) },
        combine(_detectedLanguages, _translations, _errorMessageRes) { langs, trans, errRes -> Triple(langs, trans, errRes) }
    ) { (t, r, user), (langs, trans, errRes) ->
        val themeTitle = t?.let { threadObj ->
            contentIndex.themes.find { it.id == threadObj.themeId }?.titleFor(current()) ?: threadObj.themeId
        }.orEmpty()
        ThreadUiState(
            thread = t,
            replies = r,
            currentUser = user,
            themeTitle = themeTitle,
            errorMessageRes = errRes,
            detectedLanguages = langs,
            translations = trans,
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        ThreadUiState()
    )

    init {
        viewModelScope.launch {
            thread.collect { t ->
                if (t != null) {
                    detectLanguage(t.id, t.body)
                }
            }
        }
        viewModelScope.launch {
            replies.collect { list ->
                for (r in list) {
                    detectLanguage(r.id, r.body)
                }
            }
        }
    }

    private fun detectLanguage(postId: String, text: String) {
        if (_detectedLanguages.value.containsKey(postId)) return
        viewModelScope.launch {
            val lang = languageDetector.detect(text)
            if (lang != null) {
                _detectedLanguages.update { it + (postId to lang) }
            }
        }
    }

    fun translatePost(postId: String, text: String) {
        viewModelScope.launch {
            val appLang = current().tag
            val detected = _detectedLanguages.value[postId] ?: "en"
            val sourceLang = if (detected == "ro") "ro" else "en"
            val targetLang = appLang

            _translations.update { it + (postId to TranslationInfo(status = TranslateStatus.Downloading)) }

            try {
                _translations.update { it + (postId to TranslationInfo(status = TranslateStatus.Translating)) }
                val translated = textTranslator.translate(text, sourceLang, targetLang)
                _translations.update {
                    it + (postId to TranslationInfo(status = TranslateStatus.Translated, translatedText = translated, showOriginal = false))
                }
            } catch (_: Exception) {
                _translations.update {
                    it + (postId to TranslationInfo(status = TranslateStatus.Error, errorMessageRes = R.string.forum_translation_error))
                }
            }
        }
    }

    fun toggleOriginal(postId: String) {
        _translations.update { map ->
            val info = map[postId] ?: return@update map
            map + (postId to info.copy(showOriginal = !info.showOriginal))
        }
    }

    private fun handleError(e: Throwable): Int {
        return if (e is ForumException) e.messageRes else R.string.forum_error_generic
    }

    fun createReply(body: String, sourceUrl: String?, onComplete: (Result<Unit>) -> Unit) {
        viewModelScope.launch {
            val result = forumRepository.createReply(threadId, body, sourceUrl)
            result.onFailure { e ->
                _errorMessageRes.value = handleError(e)
            }
            onComplete(result)
        }
    }

    fun updateReply(replyId: String, body: String, sourceUrl: String?, onComplete: (Result<Unit>) -> Unit) {
        viewModelScope.launch {
            val result = forumRepository.updateReply(threadId, replyId, body, sourceUrl)
            result.onFailure { e ->
                _errorMessageRes.value = handleError(e)
            }
            onComplete(result)
        }
    }

    fun deleteReply(replyId: String, onComplete: (Result<Unit>) -> Unit) {
        viewModelScope.launch {
            val result = forumRepository.deleteReply(threadId, replyId)
            result.onFailure { e ->
                _errorMessageRes.value = handleError(e)
            }
            onComplete(result)
        }
    }

    fun deleteThread(onComplete: (Result<Unit>) -> Unit) {
        viewModelScope.launch {
            val result = forumRepository.deleteThread(threadId)
            result.onFailure { e ->
                _errorMessageRes.value = handleError(e)
            }
            onComplete(result)
        }
    }

    fun report(path: String, reason: String, onComplete: (Result<Unit>) -> Unit) {
        viewModelScope.launch {
            val result = forumRepository.report(path, reason)
            result.onFailure { e ->
                _errorMessageRes.value = handleError(e)
            }
            onComplete(result)
        }
    }

    override fun onCleared() {
        languageDetector.close()
        textTranslator.close()
    }
}
