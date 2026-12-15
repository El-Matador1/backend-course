package com.example.concurrent

import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.routing.*

fun Application.module(dashboardService: DashboardService = DashboardService()) {
    install(ContentNegotiation) {
        json()
    }
    routing {
        dashboardRoutes(dashboardService)
    }
}

fun main() {
    embeddedServer(Netty, port = 8080, host = "0.0.0.0") {
        module()
    }.start(wait = true)
}
