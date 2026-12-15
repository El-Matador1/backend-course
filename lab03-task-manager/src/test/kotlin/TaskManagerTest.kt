import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

class TaskManagerTest {

    @Test
    fun `createTask validates blank and overly long inputs`() {
        val service = TaskService(TaskRepository())

        val blankResult = service.createTask("   ", "desc")
        assertIs<TaskResult.ValidationError>(blankResult)
        assertTrue(blankResult.errors.any { it.contains("blank", ignoreCase = true) })

        val longTitle = service.createTask("a".repeat(101), "")
        assertIs<TaskResult.ValidationError>(longTitle)

        val longDesc = service.createTask("Valid", "b".repeat(1001))
        assertIs<TaskResult.ValidationError>(longDesc)
    }

    @Test
    fun `full repository and service lifecycle works`() {
        val repo = TaskRepository()
        val service = TaskService(repo)

        val created = service.createTask("Build API", "Create REST endpoints", setOf("kotlin", "backend"))
        assertIs<TaskResult.Success>(created)
        val id = created.task.id

        assertEquals(1, repo.findByTag("kotlin").size)
        assertEquals(1, repo.searchByTitle("api").size)
        assertEquals(1, service.searchTasks("REST").size)

        val toggled = service.toggleTask(id)
        assertIs<TaskResult.Success>(toggled)
        assertTrue(toggled.task.completed)

        assertEquals(mapOf("total" to 1, "completed" to 1, "pending" to 0), service.getStatistics())

        assertTrue(service.deleteTask(id))
        assertFalse(service.deleteTask(id))
        assertIs<TaskResult.NotFound>(service.getTask(id))
    }
}
