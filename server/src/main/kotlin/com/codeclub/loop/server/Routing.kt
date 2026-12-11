package com.codeclub.loop.server

import com.codeclub.loop.server.extras.configureUploadRoutes
import com.codeclub.loop.server.repository.PostRepository
import com.codeclub.loop.shared.CreatePostRequest
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.plugins.BadRequestException
import io.ktor.server.plugins.NotFoundException
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.response.respondText
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.route
import io.ktor.server.routing.routing

fun Application.configureRouting(repository: PostRepository) {
    routing {
        // Hotové: rychlá kontrola, že server běží. Otevři http://localhost:8080/health
        get("/health") {
            call.respondText("OK")
        }

        route("/posts") {

            get {
                val query = call.request.queryParameters["q"]?.trim().orEmpty()
                val sort = call.request.queryParameters["sort"]?.trim()?.lowercase()
                var posts = repository.getAll()
                if (query.isNotBlank()) {
                    posts = posts.filter {
                        it.caption.contains(query, ignoreCase = true) ||
                            it.author.contains(query, ignoreCase = true)
                    }
                }
                if (sort == "likes") posts = posts.sortedWith(
                    compareByDescending<com.codeclub.loop.shared.PostDto> { it.likes }
                        .thenByDescending { it.id }
                )
                call.respond(posts)
            }

            post {
                val request = call.receive<CreatePostRequest>()
                if (request.author.isBlank() || request.imageUrl.isBlank()) {
                    throw BadRequestException("author a imageUrl jsou povinné")
                }
                val created = repository.add(request)
                call.respond(HttpStatusCode.Created, created)
            }

            post("/{id}/like") {
                val id = call.parameters["id"]?.toIntOrNull()
                    ?: throw BadRequestException("id musí být číslo")
                val updated = repository.like(id)
                    ?: throw NotFoundException("Příspěvek $id neexistuje")
                call.respond(updated)
            }
        }

        // BONUS: POST /upload + statické soubory /uploads/… (hotové, viz extras/UploadRoutes.kt)
        configureUploadRoutes()
    }
}