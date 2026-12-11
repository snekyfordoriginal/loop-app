package com.codeclub.loop.shared

import kotlinx.serialization.Serializable

/**
 * Odpověď serveru na `POST /upload` (bonus – nahrávání vlastních fotek).
 * [imageUrl] je relativní cesta, např. `/uploads/3f2a….jpg`.
 */
@Serializable
data class UploadResponse(
    val imageUrl: String,
)
