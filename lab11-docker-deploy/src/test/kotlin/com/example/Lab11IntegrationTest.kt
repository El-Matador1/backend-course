package com.example

import com.example.database.DatabaseFactory
import com.example.repositories.PostgresTaskRepository
import com.example.services.TaskService
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.server.testing.*
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.test.*

class Lab11IntegrationTest {

    companion object {
        private var initialized = false

        fun ensureDb() {
            if (!initialized) {
                DatabaseFactory.init(
                    jdbcUrl = "jdbc:h2:mem:lab11_tasks;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
                    user = "sa",
                    password = "",
                    driverClassName = "org.h2.Driver"
                )
                initialized = true
            }
        }
    }

    @Test
    fun `health and authenticated task lifecycle work end-to-end`() = testApplication {
        ensureDb()
        application {
            module(TaskService(PostgresTaskRepository()), initDatabase = false)
        }

        val health = client.get("/health")
        assertEquals(HttpStatusCode.OK, health.status)
        assertTrue(health.bodyAsText().contains("UP"))

        val unauth = client.get("/api/tasks")
        assertEquals(HttpStatusCode.Unauthorized, unauth.status)

        val login = client.post("/api/auth/login") {
            contentType(ContentType.Application.Json)
            setBody("""{"username":"alice","password":"alice123"}""")
        }
        assertEquals(HttpStatusCode.OK, login.status)
        val token = Json.parseToJsonElement(login.bodyAsText())
            .jsonObject["token"]!!.jsonPrimitive.content

        val created = client.post("/api/tasks") {
            bearerAuth(token)
            contentType(ContentType.Application.Json)
            setBody("""{"title":"Dockerize service","description":"Fat JAR and compose","priority":5}""")
        }
        assertEquals(HttpStatusCode.Created, created.status)
        assertTrue(created.bodyAsText().contains("Dockerize service"))
    }
}
