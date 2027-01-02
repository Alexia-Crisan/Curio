package com.example.curio.feature.forum

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.curio.domain.ForumRepository
import com.example.curio.domain.Reply
import com.example.curio.domain.Thread
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ModeratorViewModel(
    private val forumRepository: ForumRepository,
) : ViewModel() {

    val queue: StateFlow<List<Thread>> = forumRepository.moderationQueue()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val heldReplies: StateFlow<List<Reply>> = forumRepository.heldReplies()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun setStatus(path: String, status: String, reason: String?, onComplete: (Result<Unit>) -> Unit = {}) {
        viewModelScope.launch {
            val result = forumRepository.setStatus(path, status, reason)
            onComplete(result)
        }
    }
}
