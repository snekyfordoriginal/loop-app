package com.codeclub.loop.ui.feed

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codeclub.loop.AppContainer
import com.codeclub.loop.data.ApiClient
import com.codeclub.loop.shared.PostDto
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SearchViewModel(private val api: ApiClient) : ViewModel() {
    private val _state = MutableStateFlow<FeedUiState>(FeedUiState.Loading)
    val state: StateFlow<FeedUiState> = _state.asStateFlow()

    fun like(postId: Int, query: String) {
        viewModelScope.launch {
            try {
                api.likePost(postId)
                search(query)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _state.value = FeedUiState.Error("Lajk se nepodařilo uložit.")
            }
        }
    }

    fun search(query: String) {
        viewModelScope.launch {
            if (query.isBlank()) {
                _state.value = FeedUiState.Success(emptyList())
                return@launch
            }
            _state.value = FeedUiState.Loading
            try {
                _state.value = FeedUiState.Success(api.getPosts(query = query))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.value = FeedUiState.Error("Vyhledávání selhalo. Zkontroluj server.")
            }
        }
    }
}

@Composable
fun SearchScreen(viewModel: SearchViewModel = viewModel { SearchViewModel(AppContainer.apiClient) }) {
    var query by remember { mutableStateOf("") }
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(query) {
        kotlinx.coroutines.delay(300)
        viewModel.search(query.trim())
    }
    androidx.compose.foundation.layout.Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        OutlinedTextField(
            value = query, onValueChange = { query = it },
            label = { Text("Hledat podle popisku nebo přezdívky") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )
        when (val current = state) {
            FeedUiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            is FeedUiState.Error -> Text(current.message)
            is FeedUiState.Success -> LazyColumn(
                contentPadding = PaddingValues(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(current.posts, key = { it.id }) { post ->
                    PostCard(post = post, onLikeClick = { viewModel.like(post.id, query.trim()) })
                }
                if (current.posts.isEmpty() && query.isNotBlank()) item { Text("Nic jsme nenašli.") }
            }
        }
    }
}
