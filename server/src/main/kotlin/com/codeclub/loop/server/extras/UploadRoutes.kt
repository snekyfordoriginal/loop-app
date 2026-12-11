package com.codeclub.loop.server.extras

import com.codeclub.loop.shared.UploadResponse
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.PartData
import io.ktor.http.content.forEachPart
import io.ktor.server.http.content.staticFiles
import io.ktor.server.request.receiveMultipart
import io.ktor.server.response.respond
import io.ktor.server.response.respondText
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import io.ktor.utils.io.readRemaining
import kotlinx.io.readByteArray
import java.io.File
import java.util.UUID

/*
 * BONUS: Nahrávání fotek (HOTOVO – stačí použít z Androidu přes ApiClient.uploadImage).
 *
 *  POST /upload          multipart/form-data s jedním souborem → { "imageUrl": "/uploads/<uuid>.jpg" }
 *  GET  /uploads/<file>  vrátí uložený obrázek
 *
 * Pozor: na Render.com (free) se disk při každém nasazení/restartu maže – nahrané fotky zmizí.
 */

private const val MAX_UPLOAD_BYTES = 5L * 1024 * 1024 // 5 MB

private val uploadDir = File("uploads")

fun Route.configureUploadRoutes() {
    uploadDir.mkdirs()

    // Statické soubory: /uploads/abc.jpg → ./uploads/abc.jpg
    staticFiles("/uploads", uploadDir)

    post("/upload") {
        val multipart = call.receiveMultipart()
        var savedFileName: String? = null
        var tooLarge = false

        multipart.forEachPart { part ->
            if (part is PartData.FileItem && savedFileName == null && !tooLarge) {
                // Přečteme max. limit + 1 bajt – tím poznáme, že je soubor moc velký,
                // aniž bychom celý obří soubor načítali do paměti.
                val bytes = part.provider().readRemaining(MAX_UPLOAD_BYTES + 1).readByteArray()
                if (bytes.size > MAX_UPLOAD_BYTES) {
                    tooLarge = true
                } else if (bytes.isNotEmpty()) {
                    val fileName = "${UUID.randomUUID()}.jpg"
                    File(uploadDir, fileName).writeBytes(bytes)
                    savedFileName = fileName
                }
            }
            part.dispose()
        }

        val fileName = savedFileName
        when {
            tooLarge -> call.respondText(
                text = "Soubor je větší než ${MAX_UPLOAD_BYTES / 1024 / 1024} MB",
                status = HttpStatusCode.PayloadTooLarge,
            )

            fileName == null -> call.respondText(
                text = "Chybí soubor (multipart/form-data)",
                status = HttpStatusCode.BadRequest,
            )

            else -> call.respond(HttpStatusCode.Created, UploadResponse(imageUrl = "/uploads/$fileName"))
        }
    }
}
