package com.example

import com.example.cache.TaskCache
import com.example.database.DatabaseFactory
import com.example.repositories.PostgresTaskRepository
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.server.testing.*
import kotlin.test.*

class MicroserviceTest {

    companion object {
        private var initialized = false

        fun ensureDb() {
            if (!initialized) {
                DatabaseFactory.init(
                    jdbcUrl = "jdbc:h2:mem:lab12_tasks;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
                    user = "sa",
                    password = "",
                    driverClassName = "org.h2.Driver"
                )
                initialized = true
            }
        }
    }

    @Test
    fun `health, prometheus metrics, caching, and error handling work end-to-end`() = testApplication {
        ensureDb()
        val cache = TaskCache()
        application {
            module(PostgresTaskRepository(), cache, initDatabase = false)
        }

        // Health check
        val health = client.get("/health")
        assertEquals(HttpStatusCode.OK, health.status)
        assertTrue(health.bodyAsText().contains("UP"))

        // Create task (populates cache)
        val created = client.post("/api/tasks") {
            contentType(ContentType.Application.Json)
            setBody("""{"title":"Final Project","description":"Complete microservice","priority":5}""")
        }
        assertEquals(HttpStatusCode.Created, created.status)

        // First GET hits cache (populated on create), second GET also hits cache
        assertEquals(HttpStatusCode.OK, client.get("/api/tasks/1").status)
        assertEquals(HttpStatusCode.OK, client.get("/api/tasks/1").status)

        // Check cache stats endpoint
        val cacheStats = client.get("/metrics/cache")
        assertEquals(HttpStatusCode.OK, cacheStats.status)
        val statsBody = cacheStats.bodyAsText()
        assertTrue(statsBody.contains(""""hitCount":2"""), "Expected 2 cache hits, got: $statsBody")

        // Check Prometheus metrics endpoint
        val prometheus = client.get("/metrics")
        assertEquals(HttpStatusCode.OK, prometheus.status)
        assertTrue(prometheus.bodyAsText().contains("ktor_http_server_requests"))

        // Delete invalidates cache entry
        assertEquals(HttpStatusCode.NoContent, client.delete("/api/tasks/1").status)
        assertEquals(HttpStatusCode.NotFound, client.get("/api/tasks/1").status)

        // StatusPages formats unknown routes as JSON ErrorResponse
        val unknown = client.get("/api/nonexistent")
        assertEquals(HttpStatusCode.NotFound, unknown.status)
        assertTrue(unknown.bodyAsText().contains("Resource not found"))
    }
}
