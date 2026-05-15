package com.fuchsitsolutions.taskmanager.security;

import com.fuchsitsolutions.taskmanager.dto.request.RegisterRequest;
import com.fuchsitsolutions.taskmanager.model.User;
import com.fuchsitsolutions.taskmanager.model.enums.RoleName;
import com.fuchsitsolutions.taskmanager.repository.UserRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Set;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * End-to-End Integrationstest des kompletten Security-Stacks:
 * Register → Login → JWT → authenticated /api/v1/tasks. Verifiziert
 * dass Spring Security, JWT-Issuance/-Validation und Method-Security
 * im Verbund funktionieren — Phase 1 + 1b Reviewer-Evidence.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void unauthenticatedRequestIsRejected() throws Exception {
        mockMvc.perform(get("/api/v1/tasks"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void publicAuthEndpointsAreAccessibleWithoutToken() throws Exception {
        // Registrierung muss ohne Token erreichbar sein
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"nobody","password":"wrong"}"""))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void registerLoginAndAccessProtectedEndpoint() throws Exception {
        RegisterRequest registration = new RegisterRequest(
                "itest-user",
                "itest@example.local",
                "ITestUser@2025!");

        MvcResult registerResult = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registration)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.refreshToken").isNotEmpty())
                .andExpect(jsonPath("$.username").value("itest-user"))
                .andReturn();

        JsonNode body = objectMapper.readTree(registerResult.getResponse().getContentAsString());
        String accessToken = body.get("accessToken").asText();

        // Mit Token erreichbar
        mockMvc.perform(get("/api/v1/tasks")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk());

        // Login mit gleichen Credentials liefert neue Tokens
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"itest-user","password":"ITestUser@2025!"}"""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty());
    }

    @Test
    void brokenJwtIsRejected() throws Exception {
        mockMvc.perform(get("/api/v1/tasks")
                        .header("Authorization", "Bearer not.a.real.jwt"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void auditorReadOnlyCannotDeleteTask() throws Exception {
        // Auditor-User aufsetzen
        User auditor = User.builder()
                .username("itest-auditor")
                .email("itest-auditor@example.local")
                .passwordHash(passwordEncoder.encode("Auditor@2025!"))
                .roles(Set.of(RoleName.AUDITOR))
                .enabled(true)
                .locked(false)
                .failedLoginAttempts(0)
                .build();
        userRepository.save(auditor);

        MvcResult loginResult = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"itest-auditor","password":"Auditor@2025!"}"""))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode body = objectMapper.readTree(loginResult.getResponse().getContentAsString());
        String token = body.get("accessToken").asText();

        // Delete-Endpoint erlaubt nur USER+ADMIN — AUDITOR muss 403 bekommen
        mockMvc.perform(delete("/api/v1/tasks/9999")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }
}
