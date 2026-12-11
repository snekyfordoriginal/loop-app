
package com.codeclub.loop.data

import android.util.Log
import com.codeclub.loop.shared.CreatePostRequest
import com.codeclub.loop.shared.PostDto
import com.codeclub.loop.shared.UploadResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.parameter
import io.ktor.client.request.setBody
import io.ktor.client.request.forms.formData
import io.ktor.client.request.forms.submitFormWithBinaryData
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

/**
 * Adresa serveru.
 *
 * - Lokální server + Android emulátor: "http://10.0.2.2:8080"
 *   (10.0.2.2 je z pohledu emulátoru „localhost“ tvého počítače)
 * - Učitelský / cloudový server:
 *   "https://loop-xxxx.onrender.com" ← doplň adresu od učitele
 * - Skutečný telefon na stejné Wi-Fi: "http://<IP tvého PC>:8080"
 *
 * Bez lomítka na konci!
 *
 * TODO(LEKCE 4): Po nasazení serveru na Render/Railway
 * sem dej jeho https:// adresu.
 */
const val BASE_URL = "http://10.0.2.2:8080"

/**
 * Veškerá komunikace se serverem. Ostatní části aplikace volají
 * jen tyto metody a vůbec neřeší HTTP.
 */
class ApiClient(
    private val baseUrl: String = BASE_URL,
) {

    private val json = Json {
        ignoreUnknownKeys = true
    }

    val httpClient: HttpClient = HttpClient(OkHttp) {
        // Chyby 4xx/5xx vyhodí výjimku → zachytíš ji ve ViewModelu přes try/catch.
        expectSuccess = true

        install(ContentNegotiation) {
            json(json)
        }

        // Render/Railway free tier server po nečinnosti uspí – první požadavek
        // pak může trvat i 30–50 s.
        install(HttpTimeout) {
            requestTimeoutMillis = 60_000
            connectTimeoutMillis = 60_000
            socketTimeoutMillis = 60_000
        }

        install(Logging) {
            // Požadavky uvidíš v Logcatu pod tagem "LoopHttp".
            logger = object : Logger {
                override fun log(message: String) {
                    Log.d("LoopHttp", message)
                }
            }
            level = LogLevel.INFO
        }
    }

    /** Načte všechny příspěvky (GET /posts). */
    suspend fun getPosts(query: String? = null, sort: String? = null): List<PostDto> {
        return httpClient.get("$baseUrl/posts") {
            if (!query.isNullOrBlank()) parameter("q", query)
            if (!sort.isNullOrBlank()) parameter("sort", sort)
        }.body()
    }

    /** Vytvoří nový příspěvek (POST /posts) a vrátí ho i s ID od serveru. */
    suspend fun createPost(request: CreatePostRequest): PostDto {
        return httpClient.post("$baseUrl/posts") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()
    }

    /** Přidá lajk příspěvku (POST /posts/{id}/like). */
    suspend fun likePost(postId: Int): PostDto {
        return httpClient.post("$baseUrl/posts/$postId/like").body()
    }

    // BONUS: Pro nahrávání vlastních fotek

    /**
     * Nahraje JPEG na server (POST /upload, multipart/form-data)
     * a vrátí absolutní URL obrázku, kterou můžeš rovnou dát do
     * CreatePostRequest.imageUrl.
     *
     * Bajty získáš z rememberGalleryPicker / rememberCameraLauncher
     * v extras/MediaHelper.kt.
     */
    suspend fun uploadImage(jpegBytes: ByteArray): String {
        val response: UploadResponse = httpClient.submitFormWithBinaryData(
            url = "$baseUrl/upload",
            formData = formData {
                append(
                    key = "image",
                    value = jpegBytes,
                    headers = Headers.build {
                        append(HttpHeaders.ContentType, "image/jpeg")
                        append(
                            HttpHeaders.ContentDisposition,
                            "filename=\"photo.jpg\"",
                        )
                    },
                )
            },
        ).body()

        return baseUrl + response.imageUrl
    }
}
