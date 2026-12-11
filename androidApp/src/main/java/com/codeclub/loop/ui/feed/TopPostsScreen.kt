package com.codeclub.loop.ui.feed

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Box
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.codeclub.loop.AppContainer
import com.codeclub.loop.data.ApiClient
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class TopPostsViewModel(private val api: ApiClient) : ViewModel() {
    private val _state = MutableStateFlow<FeedUiState>(FeedUiState.Loading)
    val state: StateFlow<FeedUiState> = _state.asStateFlow()

    fun like(postId: Int) {
        viewModelScope.launch {
            try {
                api.likePost(postId)
                load()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _state.value = FeedUiState.Error("Lajk se nepodařilo uložit.")
            }
        }
    }

    fun load() {
        viewModelScope.launch {
            _state.value = FeedUiState.Loading
            try {
                _state.value = FeedUiState.Success(api.getPosts(sort = "likes").take(10))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.value = FeedUiState.Error("Nepodařilo se načíst top memy.")
            }
        }
    }
}

@Composable
fun TopPostsScreen(viewModel: TopPostsViewModel = viewModel { TopPostsViewModel(AppContainer.apiClient) }) {
    val state = viewModel.state.collectAsStateWithLifecycle().value
    LaunchedEffect(viewModel) { viewModel.load() }
    when (val current = state) {
        FeedUiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        is FeedUiState.Error -> Text(current.message, modifier = Modifier.padding(16.dp))
        is FeedUiState.Success -> LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            itemsIndexed(current.posts, key = { _, post -> post.id }) { index, post ->
                Text("${index + 1}. místo")
                PostCard(post = post, onLikeClick = { viewModel.like(post.id) })
            }
        }
    }
}
