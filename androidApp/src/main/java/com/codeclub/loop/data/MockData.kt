package com.codeclub.loop.data

import com.codeclub.loop.shared.PostDto

/**
 * Testovací data pro Compose @Preview (náhledy v Android Studiu) – fungují i bez serveru.
 * Do LEKCE 2 je vrací i ApiClient.getPosts(), pak už jen náhledy.
 * Obrázky jsou z picsum.photos: `/seed/<text>` vrací pro stejný text vždy stejnou fotku.
 */
object MockData {

    val samplePosts: List<PostDto> = listOf(
        PostDto(
            id = 1,
            author = "kotlin_kral",
            avatarUrl = "https://picsum.photos/seed/loop-avatar-1/200",
            imageUrl = "https://picsum.photos/seed/loop-meme-1/1080/1080",
            caption = "Když to v emulátoru konečně běží a ty nevíš proč 🤡",
            likes = 42,
        ),
        PostDto(
            id = 2,
            author = "nullpointer_nela",
            avatarUrl = "https://picsum.photos/seed/loop-avatar-2/200",
            imageUrl = "https://picsum.photos/seed/loop-meme-2/1080/1080",
            caption = "Gradle sync: 3 minuty. Moje trpělivost: 3 sekundy.",
            likes = 128,
        ),
        PostDto(
            id = 3,
            author = "pan_ucitel",
            avatarUrl = "https://picsum.photos/seed/loop-avatar-3/200",
            imageUrl = "https://picsum.photos/seed/loop-meme-3/1080/1080",
            caption = "„Kdo mi smazal produkční databázi?“ – celá třída: 👀",
            likes = 7,
        ),
        PostDto(
            id = 4,
            author = "semikolon_sam",
            avatarUrl = "https://picsum.photos/seed/loop-avatar-4/200",
            imageUrl = "https://picsum.photos/seed/loop-meme-4/1080/1080",
            caption = "V Kotlinu nepíšu středníky, takže mám o 30 % víc času na memy.",
            likes = 99,
        ),
        PostDto(
            id = 5,
            author = "debug_dana",
            avatarUrl = "https://picsum.photos/seed/loop-avatar-5/200",
            imageUrl = "https://picsum.photos/seed/loop-meme-5/1080/1080",
            caption = "println(\"tady\") println(\"tady2\") println(\"proč nejsem tady??\")",
            likes = 256,
        ),
    )
}
