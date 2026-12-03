package com.example.taskmanager.controller;

import com.example.taskmanager.dto.TaskRequest;
import com.example.taskmanager.model.Priority;
import com.example.taskmanager.model.Task;
import com.example.taskmanager.model.TaskStatus;
import com.example.taskmanager.repository.TaskRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private TaskRepository taskRepository;

    @BeforeEach
    void setUp() {
        taskRepository.deleteAll();
    }

    @Test
    void createTask_validRequest_returnsCreated() throws Exception {
        TaskRequest request = TaskRequest.builder()
                .title("Build REST API")
                .description("Create Task Manager API with Spring Boot")
                .priority(Priority.HIGH)
                .status(TaskStatus.TODO)
                .build();

        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.title", is("Build REST API")))
                .andExpect(jsonPath("$.priority", is("HIGH")))
                .andExpect(jsonPath("$.status", is("TODO")));
    }

    @Test
    void createTask_blankTitle_returnsBadRequest() throws Exception {
        TaskRequest request = TaskRequest.builder()
                .title("")
                .description("Missing title")
                .build();

        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.title").exists());
    }

    @Test
    void getAllTasks_returnsListAndSupportsFilters() throws Exception {
        taskRepository.save(Task.builder()
                .title("Task 1")
                .priority(Priority.HIGH)
                .status(TaskStatus.TODO)
                .build());
        taskRepository.save(Task.builder()
                .title("Task 2")
                .priority(Priority.LOW)
                .status(TaskStatus.DONE)
                .build());

        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        mockMvc.perform(get("/api/tasks").param("status", "DONE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title", is("Task 2")));
    }

    @Test
    void getTaskById_notFound_returns404() throws Exception {
        mockMvc.perform(get("/api/tasks/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message", is("Task not found with id: 999")));
    }

    @Test
    void updateTask_existingTask_returnsUpdated() throws Exception {
        Task saved = taskRepository.save(Task.builder()
                .title("Old Title")
                .priority(Priority.MEDIUM)
                .status(TaskStatus.TODO)
                .build());

        TaskRequest updateRequest = TaskRequest.builder()
                .title("New Title")
                .description("Updated description")
                .priority(Priority.HIGH)
                .status(TaskStatus.IN_PROGRESS)
                .build();

        mockMvc.perform(put("/api/tasks/" + saved.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title", is("New Title")))
                .andExpect(jsonPath("$.status", is("IN_PROGRESS")));
    }

    @Test
    void deleteTask_existingTask_returnsNoContent() throws Exception {
        Task saved = taskRepository.save(Task.builder()
                .title("Task to delete")
                .priority(Priority.LOW)
                .status(TaskStatus.TODO)
                .build());

        mockMvc.perform(delete("/api/tasks/" + saved.getId()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/tasks/" + saved.getId()))
                .andExpect(status().isNotFound());
    }

    @Test
    void getTaskStats_returnsCountsByStatus() throws Exception {
        taskRepository.save(Task.builder().title("T1").status(TaskStatus.TODO).priority(Priority.LOW).build());
        taskRepository.save(Task.builder().title("T2").status(TaskStatus.IN_PROGRESS).priority(Priority.MEDIUM).build());
        taskRepository.save(Task.builder().title("T3").status(TaskStatus.DONE).priority(Priority.HIGH).build());

        mockMvc.perform(get("/api/tasks/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalTasks", is(3)))
                .andExpect(jsonPath("$.todoCount", is(1)))
                .andExpect(jsonPath("$.inProgressCount", is(1)))
                .andExpect(jsonPath("$.doneCount", is(1)));
    }
}
