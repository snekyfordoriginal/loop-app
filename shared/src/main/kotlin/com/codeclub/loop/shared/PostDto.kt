package com.codeclub.loop.shared

import kotlinx.serialization.Serializable

/**
 * Jeden příspěvek (meme) ve feedu.
 * Stejnou třídu používá Android aplikace i server – JSON tak vždy sedí na obou stranách.
 */
@Serializable
data class PostDto(
    val id: Int,
    val author: String,
    val avatarUrl: String,
    val imageUrl: String,
    val caption: String,
    val likes: Int,
)
