package com.example.curio.feature.forum

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.curio.domain.AccountRepository
import com.example.curio.domain.ForumRepository
import com.example.curio.domain.Thread
import com.example.curio.domain.Theme
import com.example.curio.domain.UserProfile
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ForumUiState(
    val selectedThemeId: String = "",
    val approvedThreads: List<Thread> = emptyList(),
    val myThreads: List<Thread> = emptyList(),
    val moderationQueue: List<Thread> = emptyList(),
    val currentUser: UserProfile? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
)

class ForumViewModel(
    private val forumRepository: ForumRepository,
    private val accounts: AccountRepository,
    val availableThemes: List<Theme>,
) : ViewModel() {

    private val _selectedThemeId = MutableStateFlow(
        availableThemes.firstOrNull { it.available }?.id ?: availableThemes.firstOrNull()?.id ?: ""
    )

    val currentUser: StateFlow<UserProfile?> = accounts.currentUser
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val approvedThreads: StateFlow<List<Thread>> = _selectedThemeId
        .flatMapLatest { themeId ->
            if (themeId.isBlank()) flowOf(emptyList()) else forumRepository.approvedThreads(themeId)
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val myThreads: StateFlow<List<Thread>> = currentUser
        .flatMapLatest { user ->
            if (user == null) flowOf(emptyList()) else forumRepository.myThreads(user.uid)
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val moderationQueue: StateFlow<List<Thread>> = currentUser
        .flatMapLatest { user ->
            if (user?.role == "moderator") forumRepository.moderationQueue() else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val uiState: StateFlow<ForumUiState> = combine(
        _selectedThemeId,
        approvedThreads,
        myThreads,
        moderationQueue,
        currentUser
    ) { themeId, approved, mine, modQueue, user ->
        ForumUiState(
            selectedThemeId = themeId,
            approvedThreads = approved,
            myThreads = mine,
            moderationQueue = modQueue,
            currentUser = user,
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        ForumUiState(
            selectedThemeId = _selectedThemeId.value,
            approvedThreads = approvedThreads.value,
            myThreads = myThreads.value,
            moderationQueue = moderationQueue.value,
            currentUser = currentUser.value,
        )
    )

    fun selectTheme(themeId: String) {
        _selectedThemeId.value = themeId
    }

    fun deleteThread(id: String, onComplete: (Result<Unit>) -> Unit = {}) {
        viewModelScope.launch {
            val result = forumRepository.deleteThread(id)
            onComplete(result)
        }
    }
}
