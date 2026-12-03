package com.example.tasks
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*
import org.mockito.Mockito.*
import org.springframework.web.server.ResponseStatusException
class TaskServiceTest {
    private val repository = mock(TaskRepository::class.java)
    private val service = TaskService(repository)
    @Test fun createsTask() {
        val request = TaskRequest("Learn Kotlin")
        val task = Task(1, request.title, false)
        `when`(repository.create(request)).thenReturn(task)
        assertEquals(task, service.create(request))
    }
    @Test fun missingTaskReturns404() {
        val error = assertThrows(ResponseStatusException::class.java) { service.find(99) }
        assertEquals(404, error.statusCode.value())
    }
}
