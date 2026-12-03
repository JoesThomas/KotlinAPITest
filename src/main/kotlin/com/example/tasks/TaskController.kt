package com.example.tasks

import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository
import org.springframework.stereotype.Service
import org.springframework.web.bind.annotation.*
import org.springframework.web.server.ResponseStatusException
import java.net.URI

data class Task(val id: Long, val title: String, val completed: Boolean)
data class TaskRequest(@field:NotBlank @field:Size(max = 200) val title: String, val completed: Boolean = false)

@Repository
class TaskRepository(private val jdbc: JdbcClient) {
    private fun query(sql: String) = jdbc.sql(sql)
    fun all(): List<Task> = query("SELECT id, title, completed FROM tasks ORDER BY id").query(Task::class.java).list()
    fun find(id: Long): Task? = query("SELECT id, title, completed FROM tasks WHERE id = :id")
        .param("id", id).query(Task::class.java).optional().orElse(null)
    fun create(request: TaskRequest): Task =
        query("INSERT INTO tasks(title, completed) VALUES (:title, :completed) RETURNING id, title, completed")
            .param("title", request.title.trim()).param("completed", request.completed).query(Task::class.java).single()
    fun update(id: Long, request: TaskRequest): Task? =
        query("UPDATE tasks SET title = :title, completed = :completed WHERE id = :id RETURNING id, title, completed")
            .param("id", id).param("title", request.title.trim()).param("completed", request.completed)
            .query(Task::class.java).optional().orElse(null)
    fun delete(id: Long): Boolean = query("DELETE FROM tasks WHERE id = :id").param("id", id).update() > 0
}
@Service
class TaskService(private val repository: TaskRepository) {
    private fun missing(): Nothing = throw ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found")
    fun all() = repository.all()
    fun find(id: Long) = repository.find(id) ?: missing()
    fun create(request: TaskRequest) = repository.create(request)
    fun update(id: Long, request: TaskRequest) = repository.update(id, request) ?: missing()
    fun delete(id: Long) { if (!repository.delete(id)) missing() }
}
@RestController
@RequestMapping("/api/tasks")
class TaskController(private val service: TaskService) {
    @GetMapping fun all() = service.all()
    @GetMapping("/{id}") fun find(@PathVariable("id") id: Long) = service.find(id)
    @PostMapping fun create(@Valid @RequestBody request: TaskRequest): ResponseEntity<Task> {
        val task = service.create(request)
        return ResponseEntity.created(URI.create("/api/tasks/" + task.id)).body(task)
    }
    @PutMapping("/{id}") fun update(@PathVariable("id") id: Long, @Valid @RequestBody request: TaskRequest) = service.update(id, request)
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    fun delete(@PathVariable("id") id: Long) = service.delete(id)
}
