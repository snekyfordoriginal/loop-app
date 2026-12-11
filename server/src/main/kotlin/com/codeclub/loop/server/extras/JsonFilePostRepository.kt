package com.codeclub.loop.server.extras

import com.codeclub.loop.server.repository.PostRepository
import com.codeclub.loop.shared.CreatePostRequest
import com.codeclub.loop.shared.PostDto
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import java.io.File

/**
 * Souborové úložiště. Lokálně uchová příspěvky i po restartu serveru.
 * Na Render free tieru se lokální disk může při restartu/nasazení vymazat.
 */
class JsonFilePostRepository(
    private val file: File = File("posts.json"),
) : PostRepository {

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }
    private val posts = mutableListOf<PostDto>()
    private val lock = Any()

    init {
        synchronized(lock) {
            if (file.exists()) {
                runCatching { json.decodeFromString<List<PostDto>>(file.readText()) }
                    .onSuccess { posts.addAll(it) }
                    .onFailure { throw IllegalStateException("Nepodařilo se načíst ${file.absolutePath}", it) }
            } else {
                posts.addAll(
                    listOf(
                        PostDto(1, "pan_ucitel", "https://picsum.photos/seed/pan_ucitel/200",
                            "https://picsum.photos/seed/server-1/1080/1080", "Server žije! 🎉", 0),
                        PostDto(2, "meme_master", "https://picsum.photos/seed/meme_master/200",
                            "https://picsum.photos/seed/meme-2/1080/1080", "První meme je tady 😂", 0),
                        PostDto(3, "student", "https://picsum.photos/seed/student/200",
                            "https://picsum.photos/seed/coding-3/1080/1080", "Dneska se učíme Kotlin! 💻", 0),
                    )
                )
                save()
            }
        }
    }

    private fun save() {
        file.absoluteFile.parentFile?.mkdirs()
        val temp = File(file.parentFile ?: File("."), file.name + ".tmp")
        temp.writeText(json.encodeToString(posts.toList()))
        if (!temp.renameTo(file)) {
            file.writeText(temp.readText())
            temp.delete()
        }
    }

    override fun getAll(): List<PostDto> = synchronized(lock) {
        posts.sortedByDescending { it.id }
    }

    override fun add(request: CreatePostRequest): PostDto = synchronized(lock) {
        val post = PostDto(
            id = (posts.maxOfOrNull { it.id } ?: 0) + 1,
            author = request.author.trim(),
            avatarUrl = "https://picsum.photos/seed/${request.author.trim()}/200",
            imageUrl = request.imageUrl.trim(),
            caption = request.caption.trim(),
            likes = 0,
        )
        posts.add(post)
        save()
        post
    }

    override fun like(id: Int): PostDto? = synchronized(lock) {
        val index = posts.indexOfFirst { it.id == id }
        if (index < 0) return@synchronized null
        val updated = posts[index].copy(likes = posts[index].likes + 1)
        posts[index] = updated
        save()
        updated
    }
}
