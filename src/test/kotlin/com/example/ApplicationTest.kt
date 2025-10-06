package com.example

import com.example.models.Task
import com.example.plugins.configureRouting
import com.example.plugins.configureSerialization
import com.example.plugins.configureStatusPages
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.testing.*
import kotlin.test.*

class ApplicationTest {

    @Test
    fun testGetAllTasks() {
        testApplication {
            application {
                // В тестах нужно явно указывать, какие части приложения мы тестируем
                configureRouting()
                configureSerialization()
            }
            val client = createClient {
                install(ContentNegotiation) { json() }
            }

            val response = client.get("/tasks")

            assertEquals(HttpStatusCode.OK, response.status)
            assertTrue(response.bodyAsText().contains("Почистить комнату"))
        }
    }

    @Test
    fun testPostNewTask() {
        testApplication {
            application {
                configureRouting()
                configureSerialization()
            }
            val client = createClient {
                install(ContentNegotiation) { json() }
            }

            val response = client.post("/tasks") {
                contentType(ContentType.Application.Json)
                setBody(Task(id = 0, title = "Тестовая задача", description = "Описание для теста", priority = 1))
            }

            assertEquals(HttpStatusCode.Created, response.status)
            assertTrue(response.bodyAsText().contains("Тестовая задача"))
        }
    }

    @Test
    fun testGetTaskNotFound() {
        testApplication {
            application {
                configureRouting()
                configureStatusPages() // Важно для проверки обработки ошибок
                configureSerialization()
            }
            val client = createClient {
                install(ContentNegotiation) { json() }
            }

            val response = client.get("/tasks/9999")

            assertEquals(HttpStatusCode.NotFound, response.status)
            assertTrue(response.bodyAsText().contains("Task with id 9999 not found"))
        }
    }

    @Test
    fun testDeleteTask() {
        testApplication {
            application {
                configureRouting()
                configureStatusPages()
                configureSerialization()
            }
            val client = createClient {
                install(ContentNegotiation) { json() }
            }

            // Удаляем задачу с ID=1
            val deleteResponse = client.delete("/tasks/1")
            assertEquals(HttpStatusCode.NoContent, deleteResponse.status)

            // Проверяем, что она действительно удалена
            val getResponse = client.get("/tasks/1")
            assertEquals(HttpStatusCode.NotFound, getResponse.status)
        }
    }
}