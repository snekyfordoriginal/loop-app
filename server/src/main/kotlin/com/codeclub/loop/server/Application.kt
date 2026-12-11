package com.codeclub.loop.server

import com.codeclub.loop.server.extras.JsonFilePostRepository
import com.codeclub.loop.server.repository.PostRepository
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import io.ktor.server.plugins.BadRequestException
import io.ktor.server.plugins.NotFoundException
import io.ktor.server.plugins.calllogging.CallLogging
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.plugins.cors.routing.CORS
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.response.respondText
import kotlinx.serialization.json.Json

/**
 * Vstupní bod serveru.
 * Port se bere z proměnné prostředí PORT (nastavuje ji Render / Railway), lokálně 8080.
 */
fun main() {
    val port = System.getenv("PORT")?.toIntOrNull() ?: 8080
    embeddedServer(
        factory = Netty,
        port = port,
        host = "0.0.0.0", // poslouchej na všech síťových rozhraních (nutné pro Docker i emulátor)
        module = Application::module,
    ).start(wait = true)
}


/** Sestavení celé aplikace – pluginy + routy. */
fun Application.module() {
    // Sem v BONUSU stačí dát JsonFilePostRepository() a data přežijí restart serveru.
    val repository: PostRepository = JsonFilePostRepository()

    configureSerialization()
    configureCors()
    configureStatusPages()
    install(CallLogging)
    configureRouting(repository)
}

private fun Application.configureSerialization() {
    install(ContentNegotiation) {
        json(
            Json {
                prettyPrint = true
                ignoreUnknownKeys = true
            },
        )
    }
}

private fun Application.configureCors() {
    install(CORS) {
        // Školní projekt: povolíme všechny domény. V produkci bys sem dal jen svoje.
        anyHost()
        allowMethod(HttpMethod.Get)
        allowMethod(HttpMethod.Post)
        allowHeader(HttpHeaders.ContentType)
    }
}

private fun Application.configureStatusPages() {
    install(StatusPages) {
        // Špatný vstup (např. nevalidní JSON nebo id, které není číslo) → 400
        exception<BadRequestException> { call, cause ->
            call.respondText(
                text = "400 Bad Request: ${cause.message}",
                status = HttpStatusCode.BadRequest,
            )
        }
        // Nenalezený příspěvek (throw NotFoundException("…")) → 404
        exception<NotFoundException> { call, cause ->
            call.respondText(
                text = "404 Not Found: ${cause.message}",
                status = HttpStatusCode.NotFound,
            )
        }
        // Neznámá adresa → 404
        status(HttpStatusCode.NotFound) { call, status ->
            call.respondText(text = "404: Tahle adresa neexistuje 🤷", status = status)
        }
        // Cokoliv jiného → 500 (a výpis chyby do konzole)
        exception<Throwable> { call, cause ->
            call.application.environment.log.error("Neošetřená chyba", cause)
            call.respondText(
                text = "500: Něco se pokazilo na serveru – mrkni do konzole.",
                status = HttpStatusCode.InternalServerError,
            )
        }
    }
}
