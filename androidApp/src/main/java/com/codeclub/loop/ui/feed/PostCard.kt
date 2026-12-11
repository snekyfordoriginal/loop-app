package com.codeclub.loop.ui.feed

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.codeclub.loop.data.MockData
import com.codeclub.loop.shared.PostDto
import com.codeclub.loop.ui.theme.LoopTheme
import com.codeclub.loop.ui.theme.likeRed
import kotlinx.coroutines.delay

@Composable
fun PostCard(
    post: PostDto,
    onLikeClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showHeart by remember(post.id) { mutableStateOf(false) }
    LaunchedEffect(showHeart) {
        if (showHeart) {
            delay(800)
            showHeart = false
        }
    }

    Card(modifier = modifier.fillMaxWidth()) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AsyncImage(
                    model = post.avatarUrl,
                    contentDescription = "Avatar ${post.author}",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(40.dp).clip(CircleShape),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(text = post.author, style = MaterialTheme.typography.titleSmall)
            }

            Box(
                modifier = Modifier.fillMaxWidth().aspectRatio(1f)
                    .pointerInput(post.id) {
                        detectTapGestures(onDoubleTap = {
                            onLikeClick()
                            showHeart = true
                        })
                    },
                contentAlignment = Alignment.Center,
            ) {
                AsyncImage(
                    model = post.imageUrl,
                    contentDescription = post.caption,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().aspectRatio(1f),
                )
                androidx.compose.animation.AnimatedVisibility(
                    visible = showHeart,
                    enter = scaleIn() + fadeIn(),
                    exit = fadeOut(),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Favorite,
                        contentDescription = "Lajk",
                        tint = Color.White,
                        modifier = Modifier.size(96.dp),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(end = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onLikeClick) {
                    Icon(imageVector = Icons.Filled.Favorite, contentDescription = "Líbí se mi", tint = likeRed)
                }
                Text(text = "${post.likes} lajků", style = MaterialTheme.typography.labelLarge)
            }
            Text(
                text = post.caption,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                style = MaterialTheme.typography.bodyMedium,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PostCardPreview() {
    LoopTheme {
        PostCard(post = MockData.samplePosts.first(), onLikeClick = {})
    }
}
