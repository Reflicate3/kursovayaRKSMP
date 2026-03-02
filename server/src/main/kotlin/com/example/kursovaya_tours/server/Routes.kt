package com.example.kursovaya_tours.server

import com.example.kursovaya_tours.server.model.AuthResponse
import com.example.kursovaya_tours.server.model.BookingResponse
import com.example.kursovaya_tours.server.model.CreateBookingRequest
import com.example.kursovaya_tours.server.model.LoginRequest
import com.example.kursovaya_tours.server.model.RegisterRequest
import com.example.kursovaya_tours.server.model.TourResponse
import com.example.kursovaya_tours.server.model.UserResponse
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.application.call
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.route
import io.ktor.server.routing.routing
import org.jetbrains.exposed.sql.ResultRow
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.and
import org.jetbrains.exposed.sql.deleteWhere
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction
import java.util.UUID

fun Application.configureRoutes() {
    routing {
        route("/auth") {
            post("/register") {
                val request = call.receive<RegisterRequest>()
                val name = request.name.trim()
                val email = request.email.trim().lowercase()
                val password = request.password

                if (name.isBlank()) throw IllegalArgumentException("Введите имя.")
                if (email.isBlank()) throw IllegalArgumentException("Введите email.")
                if (password.isBlank()) throw IllegalArgumentException("Введите пароль.")

                val userResponse = transaction {
                    val userExists = UsersTable.selectAll().any { row ->
                        row[UsersTable.email] == email
                    }
                    if (userExists) throw IllegalArgumentException("Пользователь с таким email уже существует.")

                    val insertStatement = UsersTable.insert {
                        it[UsersTable.name] = name
                        it[UsersTable.email] = email
                        it[UsersTable.passwordHash] = PasswordHasher.hash(password)
                        it[UsersTable.phone] = null
                        it[UsersTable.createdAt] = DateFormats.nowDateTime()
                    }

                    val userId = checkNotNull(insertStatement[UsersTable.id])
                    UserResponse(
                        id = userId.toString(),
                        name = name,
                        email = email,
                        phone = null
                    )
                }

                val token = AuthTokenStore.issueToken(userResponse.id.toInt())
                call.respond(AuthResponse(token = token, user = userResponse))
            }

            post("/login") {
                val request = call.receive<LoginRequest>()
                val login = request.login.trim()
                val password = request.password
                if (login.isBlank()) throw IllegalArgumentException("Введите email или телефон.")
                if (password.isBlank()) throw IllegalArgumentException("Введите пароль.")

                val user = transaction {
                    UsersTable.selectAll().firstOrNull { row ->
                        row[UsersTable.email] == login.lowercase() || row[UsersTable.phone] == login
                    } ?: throw IllegalArgumentException("Неверный email/телефон или пароль.")
                }

                val isPasswordValid = user[UsersTable.passwordHash] == PasswordHasher.hash(password)
                if (!isPasswordValid) {
                    throw IllegalArgumentException("Неверный email/телефон или пароль.")
                }

                val userResponse = user.toUserResponse()
                val token = AuthTokenStore.issueToken(userResponse.id.toInt())
                call.respond(AuthResponse(token = token, user = userResponse))
            }
        }

        get("/tours") {
            val query = call.request.queryParameters["query"].orEmpty().trim()
            val tours = transaction {
                ToursTable.selectAll().map { row -> row.toTourResponse() }
            }

            val filteredTours = if (query.isBlank()) {
                tours
            } else {
                tours.filter { tour ->
                    listOf(tour.title, tour.country, tour.city).any { field ->
                        field.contains(query, ignoreCase = true)
                    }
                }
            }

            call.respond(filteredTours)
        }

        get("/tours/{id}") {
            val tourId = call.parameters["id"] ?: throw IllegalArgumentException("Не передан id путёвки.")
            val tour = transaction {
                ToursTable.selectAll().firstOrNull { row -> row[ToursTable.id] == tourId }
                    ?.toTourResponse()
            } ?: throw NoSuchElementException("Путёвка не найдена.")

            call.respond(tour)
        }

        route("/bookings") {
            post {
                val userId = call.requireUserId()
                val request = call.receive<CreateBookingRequest>()

                if (request.personsCount <= 0) throw IllegalArgumentException("Количество человек должно быть больше нуля.")
                if (request.phone.trim().isBlank()) throw IllegalArgumentException("Введите телефон.")

                val booking = transaction {
                    val tour = ToursTable.selectAll().firstOrNull { row ->
                        row[ToursTable.id] == request.tourId
                    } ?: throw NoSuchElementException("Путёвка не найдена.")

                    val bookingId = UUID.randomUUID().toString()
                    val totalPrice = tour[ToursTable.price] * request.personsCount
                    val dates = "${tour[ToursTable.startDate]} - ${tour[ToursTable.endDate]}"
                    val createdAt = DateFormats.nowDateTime()

                    BookingsTable.insert {
                        it[id] = bookingId
                        it[BookingsTable.userId] = userId
                        it[tourId] = request.tourId
                        it[tourTitle] = tour[ToursTable.title]
                        it[BookingsTable.dates] = dates
                        it[personsCount] = request.personsCount
                        it[BookingsTable.totalPrice] = totalPrice
                        it[status] = "CREATED"
                        it[phone] = request.phone.trim()
                        it[BookingsTable.createdAt] = createdAt
                    }

                    BookingResponse(
                        id = bookingId,
                        tourId = request.tourId,
                        tourTitle = tour[ToursTable.title],
                        dates = dates,
                        personsCount = request.personsCount,
                        totalPrice = totalPrice,
                        status = "CREATED",
                        createdAt = createdAt
                    )
                }

                call.respond(booking)
            }

            get("/my") {
                val userId = call.requireUserId()
                val bookings = transaction {
                    BookingsTable.selectAll()
                        .where { BookingsTable.userId eq userId }
                        .map { row ->
                            BookingResponse(
                                id = row[BookingsTable.id],
                                tourId = row[BookingsTable.tourId],
                                tourTitle = row[BookingsTable.tourTitle],
                                dates = row[BookingsTable.dates],
                                personsCount = row[BookingsTable.personsCount],
                                totalPrice = row[BookingsTable.totalPrice],
                                status = row[BookingsTable.status],
                                createdAt = row[BookingsTable.createdAt]
                            )
                        }
                        .reversed()
                }

                call.respond(bookings)
            }

            delete("/{id}") {
                val userId = call.requireUserId()
                val bookingId = call.parameters["id"] ?: throw IllegalArgumentException("Не передан id бронирования.")

                val deletedRows = transaction {
                    BookingsTable.deleteWhere { (BookingsTable.id eq bookingId) and (BookingsTable.userId eq userId) }
                }

                if (deletedRows == 0) {
                    throw NoSuchElementException("Бронирование не найдено.")
                }

                call.respond(HttpStatusCode.NoContent)
            }
        }
    }
}

private fun ResultRow.toTourResponse(): TourResponse = TourResponse(
    id = this[ToursTable.id],
    title = this[ToursTable.title],
    country = this[ToursTable.country],
    city = this[ToursTable.city],
    startDate = this[ToursTable.startDate],
    endDate = this[ToursTable.endDate],
    price = this[ToursTable.price],
    description = this[ToursTable.description],
    hotel = this[ToursTable.hotel],
    imageUrl = this[ToursTable.imageUrl]
)

private fun ResultRow.toUserResponse(): UserResponse = UserResponse(
    id = this[UsersTable.id].toString(),
    name = this[UsersTable.name],
    email = this[UsersTable.email],
    phone = this[UsersTable.phone]
)

private fun io.ktor.server.application.ApplicationCall.requireUserId(): Int {
    val authHeader = request.headers[HttpHeaders.Authorization]
        ?: throw IllegalStateException("Требуется авторизация.")

    val token = authHeader.removePrefix("Bearer ").trim()
    if (token.isBlank()) throw IllegalStateException("Неверный токен.")

    return AuthTokenStore.resolveUserId(token)
        ?: throw IllegalStateException("Токен недействителен.")
}
