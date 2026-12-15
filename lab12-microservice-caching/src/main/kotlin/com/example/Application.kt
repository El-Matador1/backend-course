package com.example

import com.example.cache.TaskCache
import com.example.database.DatabaseFactory
import com.example.plugins.*
import com.example.repositories.PostgresTaskRepository
import com.example.repositories.TaskRepository
import com.example.routes.taskRoutes
import com.example.services.CachedTaskService
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.routing.*

fun Application.module(
    repository: TaskRepository = PostgresTaskRepository(),
    cache: TaskCache = TaskCache(),
    initDatabase: Boolean = true
) {
    if (initDatabase) {
        DatabaseFactory.init()
    }

    val service = CachedTaskService(repository, cache)
    val prometheusRegistry = configureMetrics()

    configureLogging()
    configureErrorHandling()
    install(ContentNegotiation) {
        json()
    }

    routing {
        healthAndMetricsRoutes(cache, prometheusRegistry)
        taskRoutes(service)
    }
}

fun main() {
    val port = System.getenv("PORT")?.toIntOrNull() ?: 8080
    embeddedServer(Netty, port = port, host = "0.0.0.0") {
        module()
    }.start(wait = true)
}
