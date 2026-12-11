package com.codeclub.loop.shared

import kotlinx.serialization.Serializable

/**
 * Tělo požadavku `POST /posts`.
 * ID, avatar a počet lajků doplní server.
 */
@Serializable
data class CreatePostRequest(
    val author: String,
    val imageUrl: String,
    val caption: String,
)
