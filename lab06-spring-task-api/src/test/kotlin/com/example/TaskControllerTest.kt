package com.example

import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import org.springframework.web.context.WebApplicationContext

@SpringBootTest
class TaskControllerTest {

    @Autowired
    private lateinit var webApplicationContext: WebApplicationContext

    private lateinit var mockMvc: MockMvc

    @BeforeEach
    fun setup() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build()
    }

    @Test
    fun `full task lifecycle and filters work through Spring Boot controller`() {
        // Create a high-priority task
        mockMvc.perform(
            post("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"title":"Learn Spring Boot","description":"Build APIs","priority":4}""")
        )
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.title").value("Learn Spring Boot"))
            .andExpect(jsonPath("$.priority").value(4))

        // Validation error returns 400 with field error details
        mockMvc.perform(
            post("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"title":"","priority":10}""")
        )
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.errors").isArray)

        // Toggle completion
        mockMvc.perform(patch("/api/tasks/1/toggle"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.completed").value(true))

        // Completed filter
        mockMvc.perform(get("/api/tasks/completed"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$[0].title").value("Learn Spring Boot"))

        // High priority filter
        mockMvc.perform(get("/api/tasks/high-priority"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$[0].priority").value(4))

        // Update task
        mockMvc.perform(
            put("/api/tasks/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"title":"Master Spring Boot","description":"Updated","priority":5}""")
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.title").value("Master Spring Boot"))

        // Delete task
        mockMvc.perform(delete("/api/tasks/1"))
            .andExpect(status().isNoContent)

        // Missing task returns 404
        mockMvc.perform(get("/api/tasks/1"))
            .andExpect(status().isNotFound)
    }
}
