package com.example.services

import com.example.models.*
import com.example.repositories.TaskRepository
import io.mockk.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import kotlin.test.*

class TaskServiceTest {

    private lateinit var repository: TaskRepository
    private lateinit var service: TaskService

    @BeforeEach
    fun setup() {
        repository = mockk()
        service = TaskService(repository)
    }

    @Test
    fun `createTask should return success when input is valid`() {
        val request = CreateTaskRequest("Learn Testing", "Write tests", 3)
        val expectedTask = Task(1, "Learn Testing", "Write tests", priority = 3)

        every { repository.create(any(), any(), any()) } returns expectedTask

        val result = service.createTask(request)

        assertTrue(result is ServiceResult.Success)
        assertEquals(expectedTask, (result as ServiceResult.Success).data)
        verify(exactly = 1) { repository.create("Learn Testing", "Write tests", 3) }
    }

    @Test
    fun `createTask should return validation error when title is blank`() {
        val request = CreateTaskRequest("", "Description", 3)

        val result = service.createTask(request)

        assertTrue(result is ServiceResult.ValidationFailure)
        val errors = (result as ServiceResult.ValidationFailure).errors
        assertEquals(1, errors.size)
        assertEquals("title", errors[0].field)
        verify(exactly = 0) { repository.create(any(), any(), any()) }
    }

    @Test
    fun `createTask should return validation error when title exceeds 100 characters`() {
        val request = CreateTaskRequest("a".repeat(101), "Description", 3)

        val result = service.createTask(request)

        assertTrue(result is ServiceResult.ValidationFailure)
        val errors = (result as ServiceResult.ValidationFailure).errors
        assertTrue(errors.any { it.field == "title" })
        verify(exactly = 0) { repository.create(any(), any(), any()) }
    }

    @Test
    fun `createTask should return validation error when priority is out of range`() {
        val request = CreateTaskRequest("Valid Title", "Description", 10)

        val result = service.createTask(request)

        assertTrue(result is ServiceResult.ValidationFailure)
        val errors = (result as ServiceResult.ValidationFailure).errors
        assertTrue(errors.any { it.field == "priority" })
        verify(exactly = 0) { repository.create(any(), any(), any()) }
    }

    @Test
    fun `getTask should return success when task exists`() {
        val task = Task(1, "Existing Task", "Description")
        every { repository.findById(1) } returns task

        val result = service.getTask(1)

        assertTrue(result is ServiceResult.Success)
        assertEquals(task, (result as ServiceResult.Success).data)
    }

    @Test
    fun `getTask should return not found when task does not exist`() {
        every { repository.findById(999) } returns null

        val result = service.getTask(999)

        assertTrue(result is ServiceResult.NotFound)
    }

    @Test
    fun `updateTask should validate and update existing task`() {
        val request = CreateTaskRequest("Updated", "New desc", 5)
        val updated = Task(1, "Updated", "New desc", priority = 5)
        every { repository.update(1, "Updated", "New desc", 5) } returns updated

        val result = service.updateTask(1, request)

        assertTrue(result is ServiceResult.Success)
        assertEquals(updated, (result as ServiceResult.Success).data)
    }

    @Test
    fun `updateTask should return not found for missing task`() {
        val request = CreateTaskRequest("Updated", "New desc", 3)
        every { repository.update(99, "Updated", "New desc", 3) } returns null

        val result = service.updateTask(99, request)

        assertTrue(result is ServiceResult.NotFound)
    }

    @Test
    fun `toggleTask should return success or not found`() {
        val toggled = Task(1, "Task", completed = true)
        every { repository.toggleCompleted(1) } returns toggled
        every { repository.toggleCompleted(99) } returns null

        assertTrue(service.toggleTask(1) is ServiceResult.Success)
        assertTrue(service.toggleTask(99) is ServiceResult.NotFound)
    }

    @Test
    fun `deleteTask should return not found when task does not exist`() {
        every { repository.delete(999) } returns false

        val result = service.deleteTask(999)

        assertTrue(result is ServiceResult.NotFound)
    }

    @Test
    fun `deleteTask should return success when task is deleted`() {
        every { repository.delete(1) } returns true

        val result = service.deleteTask(1)

        assertTrue(result is ServiceResult.Success)
    }

    @Test
    fun `filter helpers return completed, pending, and high priority tasks`() {
        every { repository.findAll() } returns emptyList()
        every { repository.findByCompleted(true) } returns emptyList()
        every { repository.findByCompleted(false) } returns emptyList()
        every { repository.findByPriorityGreaterThan(3) } returns emptyList()

        assertTrue(service.getAllTasks() is ServiceResult.Success)
        assertTrue(service.getCompletedTasks() is ServiceResult.Success)
        assertTrue(service.getPendingTasks() is ServiceResult.Success)
        assertTrue(service.getHighPriorityTasks() is ServiceResult.Success)
    }
}
