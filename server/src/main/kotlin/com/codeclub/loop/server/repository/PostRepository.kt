package com.codeclub.loop.server.repository

import com.codeclub.loop.shared.CreatePostRequest
import com.codeclub.loop.shared.PostDto
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.atomic.AtomicInteger

/**
 * „Smlouva“, jak se pracuje s příspěvky. Routy znají jen tohle rozhraní,
 * takže úložiště (paměť / soubor / databáze) jde vyměnit na jednom řádku v Application.kt.
 */
interface PostRepository {
    /** Všechny příspěvky, nejnovější první. */
    fun getAll(): List<PostDto>

    /** Vytvoří nový příspěvek a vrátí ho i s přiděleným ID. */
    fun add(request: CreatePostRequest): PostDto

    /** Přidá lajk. Vrátí aktualizovaný příspěvek, nebo null, pokud ID neexistuje. */
    fun like(id: Int): PostDto?
}

/**
 * Úložiště v paměti – po restartu serveru se data ztratí (to v LEKCI 1 nevadí).
 *
 * CopyOnWriteArrayList a AtomicInteger jsou bezpečné, i když přijde víc požadavků najednou
 * (server obsluhuje každý požadavek ve vlastní korutině).
 */

class InMemoryPostRepository : PostRepository {

    private val posts = CopyOnWriteArrayList<PostDto>()
    private val nextId = AtomicInteger(1)

    init {
        add(CreatePostRequest(
            "pan_ucitel",
            "https://picsum.photos/seed/server-1/1080/1080",
            "Server žije! 🎉"
        ))

        add(CreatePostRequest(
            "meme_master",
            "https://picsum.photos/seed/meme-2/1080/1080",
            "První meme je tady 😂"
        ))

        add(CreatePostRequest(
            "student",
            "https://picsum.photos/seed/coding-3/1080/1080",
            "Dneska se učíme Kotlin! 💻"
        ))
    }

    override fun getAll(): List<PostDto> {
        return posts.sortedByDescending { it.id }
    }

    override fun add(request: CreatePostRequest): PostDto {
        val post = PostDto(
            id = nextId.getAndIncrement(),
            author = request.author,
            avatarUrl = "https://picsum.photos/seed/${request.author}/200",
            imageUrl = request.imageUrl,
            caption = request.caption,
            likes = 0,
        )

        posts.add(post)
        return post
    }

    @Synchronized
    override fun like(id: Int): PostDto? {
        val index = posts.indexOfFirst { it.id == id }

        if (index == -1) return null

        val updated = posts[index].copy(
            likes = posts[index].likes + 1
        )

        posts[index] = updated
        return updated
    }
}
