package com.example

import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Application.configureProducts() {
    try {
        val dataSource = createDataSource()
        val productService = ProductService(dataSource)

        routing {
            // List all
            get("/products") {
                val products = productService.readAll()
                call.respond(HttpStatusCode.OK, products)
            }

            // Create
            post("/products") {
                val product = call.receive<Product>()
                val id = productService.create(product)
                call.respond(HttpStatusCode.Created, id)
            }

            // Read
            get("/products/{id}") {
                val id = call.parameters["id"]?.toInt() ?: throw IllegalArgumentException("Invalid ID")
                try {
                    val product = productService.read(id)
                    call.respond(HttpStatusCode.OK, product)
                } catch (e: Exception) {
                    call.respond(HttpStatusCode.NotFound)
                }
            }

            // Update
            put("/products/{id}") {
                val id = call.parameters["id"]?.toInt() ?: throw IllegalArgumentException("Invalid ID")
                val product = call.receive<Product>()
                productService.update(id, product)
                call.respond(HttpStatusCode.OK)
            }

            // Delete
            delete("/products/{id}") {
                val id = call.parameters["id"]?.toInt() ?: throw IllegalArgumentException("Invalid ID")
                productService.delete(id)
                call.respond(HttpStatusCode.OK)
            }
        }
    } catch (e: Exception) {
        log.error("Failed to initialize Products module: ${e.message}")
    }
}
