package com.example.curio.feature.forum

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.curio.domain.AccountRepository
import com.example.curio.domain.ForumRepository
import com.example.curio.domain.Reply
import com.example.curio.domain.Thread
import com.example.curio.domain.UserProfile
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ThreadUiState(
    val thread: Thread? = null,
    val replies: List<Reply> = emptyList(),
    val currentUser: UserProfile? = null,
    val isBusy: Boolean = false,
    val errorMessage: String? = null,
)

class ThreadViewModel(
    private val forumRepository: ForumRepository,
    private val accounts: AccountRepository,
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

    val uiState: StateFlow<ThreadUiState> = combine(
        thread,
        replies,
        currentUser
    ) { t, r, user ->
        ThreadUiState(
            thread = t,
            replies = r,
            currentUser = user,
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        ThreadUiState()
    )

    fun createReply(body: String, sourceUrl: String?, onComplete: (Result<Unit>) -> Unit) {
        viewModelScope.launch {
            val result = forumRepository.createReply(threadId, body, sourceUrl)
            onComplete(result)
        }
    }

    fun updateReply(replyId: String, body: String, sourceUrl: String?, onComplete: (Result<Unit>) -> Unit) {
        viewModelScope.launch {
            val result = forumRepository.updateReply(threadId, replyId, body, sourceUrl)
            onComplete(result)
        }
    }

    fun deleteReply(replyId: String, onComplete: (Result<Unit>) -> Unit) {
        viewModelScope.launch {
            val result = forumRepository.deleteReply(threadId, replyId)
            onComplete(result)
        }
    }

    fun deleteThread(onComplete: (Result<Unit>) -> Unit) {
        viewModelScope.launch {
            val result = forumRepository.deleteThread(threadId)
            onComplete(result)
        }
    }

    fun report(path: String, reason: String, onComplete: (Result<Unit>) -> Unit) {
        viewModelScope.launch {
            val result = forumRepository.report(path, reason)
            onComplete(result)
        }
    }
}
