package com.example.kursovaya_tours.server

import com.example.kursovaya_tours.server.model.ErrorResponse
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.netty.EngineMain
import io.ktor.server.plugins.callloging.CallLogging
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.response.respond
import io.ktor.serialization.kotlinx.json.json

fun main(args: Array<String>) {
    EngineMain.main(args)
}

fun Application.module() {
    install(CallLogging)
    install(ContentNegotiation) {
        json()
    }
    install(StatusPages) {
        exception<IllegalArgumentException> { call, throwable ->
            call.respond(
                HttpStatusCode.BadRequest,
                ErrorResponse(message = throwable.message ?: "Некорректный запрос")
            )
        }
        exception<IllegalStateException> { call, throwable ->
            call.respond(
                HttpStatusCode.Unauthorized,
                ErrorResponse(message = throwable.message ?: "Операция недоступна")
            )
        }
        exception<NoSuchElementException> { call, throwable ->
            call.respond(
                HttpStatusCode.NotFound,
                ErrorResponse(message = throwable.message ?: "Данные не найдены")
            )
        }
        exception<Throwable> { call, _ ->
            call.respond(
                HttpStatusCode.InternalServerError,
                ErrorResponse(message = "Внутренняя ошибка сервера")
            )
        }
    }

    DatabaseFactory.init()
    configureRoutes()
}
