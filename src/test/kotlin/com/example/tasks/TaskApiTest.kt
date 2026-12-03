package com.example.tasks
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.testcontainers.service.connection.ServiceConnection
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*
import org.testcontainers.containers.PostgreSQLContainer
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers
@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class TaskApiTest {
    companion object {
        @Container @ServiceConnection @JvmField
        val postgres = PostgreSQLContainer<Nothing>("postgres:16")
    }
    @Autowired lateinit var mvc: MockMvc
    @Test fun lifecycle() {
        val response = mvc.perform(post("/api/tasks").contentType("application/json")
            .content("""{"title":"Learn Kotlin"}"""))
            .andExpect(status().isCreated).andReturn().response
        val location = requireNotNull(response.getHeader("Location"))
        mvc.perform(get(location)).andExpect(status().isOk).andExpect(jsonPath("$.title").value("Learn Kotlin"))
        mvc.perform(put(location).contentType("application/json")
            .content("""{"title":"Learn Kotlin","completed":true}"""))
            .andExpect(status().isOk).andExpect(jsonPath("$.completed").value(true))
        mvc.perform(delete(location)).andExpect(status().isNoContent)
        mvc.perform(get(location)).andExpect(status().isNotFound)
    }
    @Test fun rejectsBlankTitle() {
        mvc.perform(post("/api/tasks").contentType("application/json").content("""{"title":" "}"""))
            .andExpect(status().isBadRequest)
    }
}
