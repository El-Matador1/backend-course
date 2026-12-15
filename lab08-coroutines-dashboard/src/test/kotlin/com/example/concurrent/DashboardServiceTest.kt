package com.example.concurrent

import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.server.testing.*
import kotlinx.coroutines.runBlocking
import kotlin.system.measureTimeMillis
import kotlin.test.*

class DashboardServiceTest {

    @Test
    fun `getUserDashboard fetches concurrently in ~800ms rather than 1900ms`() = runBlocking {
        val service = DashboardService()

        lateinit var dashboard: UserDashboard
        val elapsed = measureTimeMillis {
            dashboard = service.getUserDashboard(1)
        }

        assertEquals(1, dashboard.profile.userId)
        assertEquals("User 1", dashboard.profile.name)
        assertEquals(3, dashboard.orders.size)
        assertEquals(274.49, dashboard.totalSpent, 0.01)
        assertEquals(1, dashboard.recommendations.size)
        assertTrue(elapsed < 1500, "Expected concurrent execution under 1500ms, took ${elapsed}ms")
    }

    @Test
    fun `getMultipleDashboards fetches 5 users concurrently`() = runBlocking {
        val service = DashboardService()

        val dashboards: List<UserDashboard>
        val elapsed = measureTimeMillis {
            dashboards = service.getMultipleDashboards((1..5).toList())
        }

        assertEquals(5, dashboards.size)
        assertEquals((1..5).toList(), dashboards.map { it.profile.userId })
        // Sequential fetching would take ~9500ms (5 users x 1900ms); concurrent must be far below that.
        assertTrue(elapsed < 4500, "Expected concurrent batch under 4500ms, took ${elapsed}ms")
    }

    @Test
    fun `REST endpoint returns user dashboard JSON`() = testApplication {
        application { module() }

        val response = client.get("/api/dashboard/1")
        assertEquals(HttpStatusCode.OK, response.status)
        val body = response.bodyAsText()
        assertTrue(body.contains("User 1"))
        assertTrue(body.contains("274.49"))

        val invalid = client.get("/api/dashboard/abc")
        assertEquals(HttpStatusCode.BadRequest, invalid.status)
    }
}
