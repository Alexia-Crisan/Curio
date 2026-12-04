package com.example.curio.feature.forum

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.curio.domain.ForumRepository
import com.example.curio.domain.PostRules
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

class ComposeViewModel(
    private val forumRepository: ForumRepository,
    private val themeId: String,
    private val threadId: String?,
) : ViewModel() {

    private val _title = MutableStateFlow("")
    val title: StateFlow<String> = _title.asStateFlow()

    private val _body = MutableStateFlow("")
    val body: StateFlow<String> = _body.asStateFlow()

    private val _sourceUrl = MutableStateFlow("")
    val sourceUrl: StateFlow<String> = _sourceUrl.asStateFlow()

    private val _titleProblem = MutableStateFlow<PostRules.Problem?>(null)
    val titleProblem: StateFlow<PostRules.Problem?> = _titleProblem.asStateFlow()

    private val _bodyProblem = MutableStateFlow<PostRules.Problem?>(null)
    val bodyProblem: StateFlow<PostRules.Problem?> = _bodyProblem.asStateFlow()

    private val _sourceProblem = MutableStateFlow<PostRules.Problem?>(null)
    val sourceProblem: StateFlow<PostRules.Problem?> = _sourceProblem.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    init {
        if (threadId != null) {
            viewModelScope.launch {
                forumRepository.thread(threadId).collect { t ->
                    if (t != null) {
                        _title.value = t.title
                        _body.value = t.body
                        _sourceUrl.value = t.sourceUrl.orEmpty()
                    }
                }
            }
        }
    }

    fun onTitleChanged(value: String) {
        _title.value = value
        validate()
    }

    fun onBodyChanged(value: String) {
        _body.value = value
        validate()
    }

    fun onSourceChanged(value: String) {
        _sourceUrl.value = value
        validate()
    }

    fun validate(): Boolean {
        val t = _title.value
        val b = _body.value
        val s = _sourceUrl.value

        val threadProblem = PostRules.checkThread(t, b, s)

        _titleProblem.value = when {
            t.trim().length < PostRules.TITLE_MIN -> PostRules.Problem.TITLE_SHORT
            t.trim().length > PostRules.TITLE_MAX -> PostRules.Problem.TITLE_LONG
            else -> null
        }

        _bodyProblem.value = when {
            b.isBlank() -> PostRules.Problem.BODY_EMPTY
            b.trim().length > PostRules.BODY_MAX -> PostRules.Problem.BODY_LONG
            else -> null
        }

        _sourceProblem.value = when {
            s.isNotBlank() && !s.trim().startsWith("https://") -> PostRules.Problem.SOURCE_NOT_HTTPS
            s.trim().length > PostRules.SOURCE_MAX -> PostRules.Problem.SOURCE_LONG
            else -> null
        }

        return threadProblem == null
    }

    fun submit(onSuccess: () -> Unit) {
        if (!validate()) return
        _isLoading.value = true
        _errorMessage.value = null
        viewModelScope.launch {
            val sUrl = _sourceUrl.value.takeIf { it.isNotBlank() }?.trim()
            val result = runCatching {
                withTimeout(15_000) {
                    if (threadId == null) {
                        forumRepository.createThread(themeId, _title.value, _body.value, sUrl)
                    } else {
                        forumRepository.updateThread(threadId, _title.value, _body.value, sUrl)
                    }
                }
            }
            _isLoading.value = false
            result.fold(
                onSuccess = { res ->
                    res.fold(
                        onSuccess = { onSuccess() },
                        onFailure = { e ->
                            Log.w("CurioForum", "Failed to submit thread", e)
                            _errorMessage.value = e.message ?: "A apărut o eroare"
                        }
                    )
                },
                onFailure = { e ->
                    Log.w("CurioForum", "Submission timeout or error", e)
                    _errorMessage.value = e.message ?: "A apărut o eroare"
                }
            )
        }
    }
}
