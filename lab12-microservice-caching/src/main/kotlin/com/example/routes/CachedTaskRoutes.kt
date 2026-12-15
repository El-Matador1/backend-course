package com.example.routes

import com.example.models.*
import com.example.plugins.ErrorResponse
import com.example.services.CachedTaskService
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.Serializable

@Serializable
data class ValidationErrorResponse(val errors: List<ValidationError>)

fun Route.taskRoutes(taskService: CachedTaskService) {
    route("/api/tasks") {
        get {
            when (val result = taskService.getAllTasks()) {
                is ServiceResult.Success -> call.respond(result.data)
                else -> call.respond(HttpStatusCode.InternalServerError, ErrorResponse("Failed to fetch tasks"))
            }
        }

        get("/{id}") {
            val id = call.parameters["id"]?.toIntOrNull()
                ?: throw IllegalArgumentException("Invalid task ID")
            when (val result = taskService.getTask(id)) {
                is ServiceResult.Success -> call.respond(result.data)
                is ServiceResult.NotFound -> call.respond(HttpStatusCode.NotFound, ErrorResponse(result.message))
                else -> call.respond(HttpStatusCode.InternalServerError, ErrorResponse("Unexpected error"))
            }
        }

        post {
            val request = call.receive<CreateTaskRequest>()
            when (val result = taskService.createTask(request)) {
                is ServiceResult.Success -> call.respond(HttpStatusCode.Created, result.data)
                is ServiceResult.ValidationFailure -> call.respond(
                    HttpStatusCode.BadRequest,
                    ValidationErrorResponse(result.errors)
                )
                else -> call.respond(HttpStatusCode.InternalServerError, ErrorResponse("Failed to create task"))
            }
        }

        put("/{id}") {
            val id = call.parameters["id"]?.toIntOrNull()
                ?: throw IllegalArgumentException("Invalid task ID")
            val request = call.receive<CreateTaskRequest>()
            when (val result = taskService.updateTask(id, request)) {
                is ServiceResult.Success -> call.respond(result.data)
                is ServiceResult.ValidationFailure -> call.respond(
                    HttpStatusCode.BadRequest,
                    ValidationErrorResponse(result.errors)
                )
                is ServiceResult.NotFound -> call.respond(HttpStatusCode.NotFound, ErrorResponse(result.message))
                else -> call.respond(HttpStatusCode.InternalServerError, ErrorResponse("Failed to update task"))
            }
        }

        delete("/{id}") {
            val id = call.parameters["id"]?.toIntOrNull()
                ?: throw IllegalArgumentException("Invalid task ID")
            when (val result = taskService.deleteTask(id)) {
                is ServiceResult.Success -> call.respond(HttpStatusCode.NoContent)
                is ServiceResult.NotFound -> call.respond(HttpStatusCode.NotFound, ErrorResponse(result.message))
                else -> call.respond(HttpStatusCode.InternalServerError, ErrorResponse("Failed to delete task"))
            }
        }
    }
}
