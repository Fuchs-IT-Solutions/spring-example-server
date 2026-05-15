package com.fuchsitsolutions.taskmanager.controller;

import com.fuchsitsolutions.taskmanager.dto.request.CreateTaskRequest;
import com.fuchsitsolutions.taskmanager.dto.response.TaskResponse;
import com.fuchsitsolutions.taskmanager.model.enums.TaskStatus;
import com.fuchsitsolutions.taskmanager.service.TaskService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Controller-Unit-Tests. SecurityFilterChain ist deaktiviert (addFilters=false),
 * Authentifizierung wird via {@link WithMockUser} simuliert. Vollständige
 * Filter-Chain-Verifikation siehe {@code AuthIntegrationTest}.
 */
@WebMvcTest(TaskController.class)
@AutoConfigureMockMvc(addFilters = false)
@WithMockUser(username = "alice", roles = "USER")
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TaskService taskService;

    @Autowired
    private ObjectMapper objectMapper;

    private TaskResponse taskResponse;

    @BeforeEach
    void setUp() {
        taskResponse = new TaskResponse(
            1L,
            "Test Task",
            "Test Description",
            TaskStatus.TODO,
            LocalDate.of(2026, 5, 15),
            LocalDateTime.now(),
            LocalDateTime.now(),
            1L,
            "Learning",
            "alice"
        );
    }

    @Test
    void testGetAllTasks() throws Exception {
        when(taskService.getAllTasks(null)).thenReturn(List.of(taskResponse));

        mockMvc.perform(get("/api/v1/tasks"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(1)))
            .andExpect(jsonPath("$[0].id", is(1)))
            .andExpect(jsonPath("$[0].title", is("Test Task")))
            .andExpect(jsonPath("$[0].ownerUsername", is("alice")));
    }

    @Test
    void testGetTaskById() throws Exception {
        when(taskService.getTaskById(1L)).thenReturn(taskResponse);

        mockMvc.perform(get("/api/v1/tasks/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id", is(1)))
            .andExpect(jsonPath("$.title", is("Test Task")));
    }

    @Test
    void testCreateTask() throws Exception {
        CreateTaskRequest request = new CreateTaskRequest(
            "New Task",
            "New Description",
            LocalDate.of(2026, 5, 20),
            null,
            TaskStatus.TODO
        );

        when(taskService.createTask(any(CreateTaskRequest.class))).thenReturn(taskResponse);

        mockMvc.perform(post("/api/v1/tasks")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id", is(1)))
            .andExpect(jsonPath("$.title", is("Test Task")));
    }

    @Test
    void testCreateTaskWithBlankTitle() throws Exception {
        CreateTaskRequest request = new CreateTaskRequest(
            "",
            "Description",
            LocalDate.of(2026, 5, 20),
            null,
            TaskStatus.TODO
        );

        mockMvc.perform(post("/api/v1/tasks")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status", is(400)))
            .andExpect(jsonPath("$.fieldErrors.title", notNullValue()));
    }

    @Test
    void testDeleteTask() throws Exception {
        mockMvc.perform(delete("/api/v1/tasks/1"))
            .andExpect(status().isNoContent());
    }
}
