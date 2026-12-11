
package com.codeclub.loop.ui.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codeclub.loop.data.ApiClient
import com.codeclub.loop.shared.PostDto
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Všechny stavy, ve kterých může být obrazovka feedu. */
sealed interface FeedUiState {
    data object Loading : FeedUiState
    data class Success(val posts: List<PostDto>, val isRefreshing: Boolean = false) : FeedUiState
    data class Error(val message: String) : FeedUiState
}

/**
 * ViewModel feedu (UDF – Unidirectional Data Flow):
 *  - UI čte stav z [uiState],
 *  - UI posílá události voláním metod (`loadPosts()`, `onLikeClick()`),
 *  - jen ViewModel mění stav.
 */
class FeedViewModel(
    private val apiClient: ApiClient,
) : ViewModel() {

    private val _uiState =
        MutableStateFlow<FeedUiState>(FeedUiState.Loading)

    val uiState: StateFlow<FeedUiState> = _uiState.asStateFlow()

    init {
        loadPosts()
    }

    fun loadPosts() {
        viewModelScope.launch {
            val previous = _uiState.value as? FeedUiState.Success
            if (previous == null) {
                _uiState.value = FeedUiState.Loading
            } else {
                _uiState.value = previous.copy(isRefreshing = true)
            }

            try {
                val posts = apiClient.getPosts()
                _uiState.value = FeedUiState.Success(posts)
            } catch (e: CancellationException) {
                // Zrušení korutiny musí pokračovat dál.
                throw e
            } catch (e: Exception) {
                val latest = _uiState.value as? FeedUiState.Success
                _uiState.value = if (latest != null) {
                    latest.copy(isRefreshing = false)
                } else {
                    FeedUiState.Error("Nepodařilo se načíst memy: ${e.message}")
                }
            }
        }
    }

    fun onLikeClick(postId: Int) {
        val current = _uiState.value as? FeedUiState.Success ?: return
        val originalPost = current.posts.firstOrNull { it.id == postId } ?: return

        // Optimistic update: počet se změní okamžitě, ještě před odpovědí serveru.
        _uiState.value = current.copy(
            posts = current.posts.map {
                if (it.id == postId) it.copy(likes = it.likes + 1) else it
            }
        )

        viewModelScope.launch {
            try {
                val updatedPost = apiClient.likePost(postId)
                val latest = _uiState.value as? FeedUiState.Success ?: return@launch
                _uiState.value = latest.copy(
                    posts = latest.posts.map {
                        if (it.id == postId) it.copy(likes = updatedPost.likes) else it
                    }
                )
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Server nedostupný: vrátíme původní počet lajků.
                val latest = _uiState.value as? FeedUiState.Success ?: return@launch
                _uiState.value = latest.copy(
                    posts = latest.posts.map {
                        if (it.id == postId) it.copy(likes = (it.likes - 1).coerceAtLeast(0)) else it
                    }
                )
            }
        }
    }
}
