package com.example.plugins

import com.example.models.Task
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.plugins.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.plugins.swagger.* // <-- ВОТ ОНА
import java.util.Collections
import java.util.concurrent.atomic.AtomicInteger

// --- Наше In-Memory хранилище ---
val tasks = Collections.synchronizedList(mutableListOf(
    Task(1, "Почистить комнату", "Пропылесосить и вытереть пыль", 2),
    Task(2, "Купить продукты", "Молоко, хлеб, яйца", 3),
    Task(3, "Сделать ДЗ по Ktor", "Реализовать REST API", 3)
))
val lastId = AtomicInteger(tasks.size)


fun Application.configureRouting() {
    routing {
        // Маршрут для Swagger UI
        swaggerUI(path = "swagger", swaggerFile = "openapi/documentation.yaml")

        // Маршруты для нашего API
        route("/tasks") {
            // ... остальной код без изменений ...
        }
    }
}