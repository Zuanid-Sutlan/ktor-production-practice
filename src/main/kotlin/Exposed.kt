package com.example

import io.ktor.http.HttpStatusCode
import io.ktor.server.application.*
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.put
import io.ktor.server.routing.routing
import kotlinx.coroutines.launch
import org.jetbrains.exposed.v1.r2dbc.R2dbcDatabase

fun Application.configureExposed() {
    val url = environment.config.property("exposed.url").getString()
    val user = environment.config.property("exposed.user").getString()
    val password = environment.config.property("exposed.password").getString()

    log.info("Connecting Exposed to $url")

    // Initialize in background to avoid Ktor module timeout
    launch {
        try {
            val database = R2dbcDatabase.connect(
                url = url,
                user = user,
                password = password,
            )
            val userService = ExposedUserService(database).also {
                it.createSchema()
            }

            routing {
                // Read all users
                get("/users") {
                    val users = userService.readAll()
                    call.respond(HttpStatusCode.OK, users)
                }

                // Create user
                post("/users") {
                    val user = call.receive<ExposedUser>()
                    val id = userService.create(user)
                    call.respond(HttpStatusCode.Created, id)
                }

                // Read user
                get("/users/{id}") {
                    val id = call.parameters["id"]?.toUInt() ?: throw IllegalArgumentException("Invalid ID")
                    val user = userService.read(id)
                    if (user != null) {
                        call.respond(HttpStatusCode.OK, user)
                    } else {
                        call.respond(HttpStatusCode.NotFound)
                    }
                }

                // Update user
                put("/users/{id}") {
                    val id = call.parameters["id"]?.toUInt() ?: throw IllegalArgumentException("Invalid ID")
                    val user = call.receive<ExposedUser>()
                    userService.update(id, user)
                    call.respond(HttpStatusCode.NoContent)
                }

                // Delete user
                delete("/users/{id}") {
                    val id = call.parameters["id"]?.toUInt() ?: throw IllegalArgumentException("Invalid ID")
                    userService.delete(id)
                    call.respond(HttpStatusCode.NoContent)
                }
            }
            log.info("Exposed module initialized successfully")
        } catch (e: Exception) {
            log.error("Failed to initialize Exposed module in background: ${e.message}")
        }
    }
}
