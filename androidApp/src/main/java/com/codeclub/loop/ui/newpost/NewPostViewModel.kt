package com.codeclub.loop.ui.newpost

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codeclub.loop.data.ApiClient
import com.codeclub.loop.extras.UserPreferences
import com.codeclub.loop.shared.CreatePostRequest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class NewPostUiState(
    val isPublishing: Boolean = false,
    val errorMessage: String? = null,
)

class NewPostViewModel(
    private val apiClient: ApiClient,
    private val userPreferences: UserPreferences,
) : ViewModel() {
    private val _uiState = MutableStateFlow(NewPostUiState())
    val uiState: StateFlow<NewPostUiState> = _uiState.asStateFlow()
    val nickname = userPreferences.nicknameFlow

    fun publish(author: String, imageUrl: String, caption: String, onSuccess: () -> Unit) {
        val cleanAuthor = author.trim()
        val cleanUrl = imageUrl.trim()
        if (cleanAuthor.isBlank()) {
            _uiState.value = NewPostUiState(errorMessage = "Zadej přezdívku.")
            return
        }
        if (cleanUrl.isBlank()) {
            _uiState.value = NewPostUiState(errorMessage = "Zadej URL obrázku.")
            return
        }
        if (!cleanUrl.startsWith("https://", true) && !cleanUrl.startsWith("http://", true)) {
            _uiState.value = NewPostUiState(errorMessage = "URL obrázku musí začínat http:// nebo https://.")
            return
        }

        _uiState.value = NewPostUiState(isPublishing = true)
        viewModelScope.launch {
            try {
                apiClient.createPost(
                    CreatePostRequest(author = cleanAuthor, imageUrl = cleanUrl, caption = caption.trim())
                )
                userPreferences.saveNickname(cleanAuthor)
                _uiState.value = NewPostUiState()
                onSuccess()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = NewPostUiState(
                    errorMessage = "Publikování selhalo. Zkontroluj server a připojení. ${e.message.orEmpty()}"
                )
            }
        }
    }
}
