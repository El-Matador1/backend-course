package com.example.plugins

import com.example.cache.TaskCache
import com.example.database.DatabaseFactory
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.metrics.micrometer.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.micrometer.prometheusmetrics.PrometheusConfig
import io.micrometer.prometheusmetrics.PrometheusMeterRegistry
import kotlinx.serialization.Serializable

@Serializable
data class HealthStatusResponse(
    val status: String,
    val database: String,
    val cacheSize: Long,
    val timestamp: Long
)

fun Application.configureMetrics(): PrometheusMeterRegistry {
    val prometheusRegistry = PrometheusMeterRegistry(PrometheusConfig.DEFAULT)
    install(MicrometerMetrics) {
        registry = prometheusRegistry
    }
    return prometheusRegistry
}

fun Route.healthAndMetricsRoutes(
    taskCache: TaskCache,
    prometheusRegistry: PrometheusMeterRegistry
) {
    get("/health") {
        val dbHealthy = DatabaseFactory.isHealthy()
        val status = if (dbHealthy) HttpStatusCode.OK else HttpStatusCode.ServiceUnavailable
        call.respond(
            status,
            HealthStatusResponse(
                status = if (dbHealthy) "UP" else "DOWN",
                database = if (dbHealthy) "UP" else "DOWN",
                cacheSize = taskCache.getStats().size,
                timestamp = System.currentTimeMillis()
            )
        )
    }

    get("/metrics/cache") {
        call.respond(taskCache.getStats())
    }

    get("/metrics") {
        call.respondText(prometheusRegistry.scrape(), ContentType.parse("text/plain; version=0.0.4; charset=utf-8"))
    }
}
