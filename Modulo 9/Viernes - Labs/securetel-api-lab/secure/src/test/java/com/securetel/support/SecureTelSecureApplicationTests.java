package com.securetel.support;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SecureTelSecureApplicationTests {
    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @Autowired
    PasswordEncoder passwordEncoder;

    @Test
    void shouldAllowAgentToReadOwnCase() throws Exception {
        String agentToken = login("agent01", "Agent123!");

        mockMvc.perform(get("/api/cases/101")
                        .header("Authorization", "Bearer " + agentToken)
                        .header("User-Agent", "Chrome"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.assignedAgentUsername").value("agent01"));
    }

    @Test
    void shouldHideOtherAgentsCaseFromAgent() throws Exception {
        String agentToken = login("agent01", "Agent123!");

        mockMvc.perform(get("/api/cases/102")
                        .header("Authorization", "Bearer " + agentToken)
                        .header("User-Agent", "Chrome"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldAllowSupervisorToReadAnyCase() throws Exception {
        String supervisorToken = login("supervisor01", "Supervisor123!");

        mockMvc.perform(get("/api/cases/102")
                        .header("Authorization", "Bearer " + supervisorToken)
                        .header("User-Agent", "Chrome"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.assignedAgentUsername").value("agent02"));
    }

    @Test
    void shouldRejectAgentApproval() throws Exception {
        String agentToken = login("agent01", "Agent123!");

        mockMvc.perform(post("/api/sim-swaps/501/approve")
                        .header("Authorization", "Bearer " + agentToken)
                        .header("Idempotency-Key", "22222222-2222-2222-2222-222222222222")
                        .header("User-Agent", "Chrome"))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldAllowSupervisorApprovalAndRejectReplay() throws Exception {
        String supervisorToken = login("supervisor01", "Supervisor123!");
        String idempotencyKey = "33333333-3333-3333-3333-333333333333";

        mockMvc.perform(post("/api/sim-swaps/501/approve")
                        .header("Authorization", "Bearer " + supervisorToken)
                        .header("Idempotency-Key", idempotencyKey)
                        .header("User-Agent", "Chrome"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"))
                .andExpect(jsonPath("$.approvedBy").value("supervisor01"));

        mockMvc.perform(post("/api/sim-swaps/501/approve")
                        .header("Authorization", "Bearer " + supervisorToken)
                        .header("Idempotency-Key", idempotencyKey)
                        .header("User-Agent", "Chrome"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("DUPLICATE_REQUEST"));
    }

    @Test
    void shouldRejectInvalidCaseRequest() throws Exception {
        String agentToken = login("agent01", "Agent123!");

        mockMvc.perform(post("/api/cases")
                        .header("Authorization", "Bearer " + agentToken)
                        .header("User-Agent", "Chrome")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerId\":-10,\"description\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    @Test
    void shouldCreateValidCase() throws Exception {
        String agentToken = login("agent01", "Agent123!");

        mockMvc.perform(post("/api/cases")
                        .header("Authorization", "Bearer " + agentToken)
                        .header("User-Agent", "Chrome")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerId\":1,\"description\":\"Customer reports intermittent connectivity again.\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.assignedAgentUsername").value("agent01"));
    }

    @Test
    void shouldUseDifferentBcryptSaltsForSamePassword() {
        String hash1 = passwordEncoder.encode("Agent123!");
        String hash2 = passwordEncoder.encode("Agent123!");

        assertThat(hash1).isNotEqualTo(hash2);
        assertThat(passwordEncoder.matches("Agent123!", hash1)).isTrue();
        assertThat(passwordEncoder.matches("Agent123!", hash2)).isTrue();
    }

    private String login(String username, String password) throws Exception {
        String response = mockMvc.perform(post("/api/auth/login")
                        .header("User-Agent", "Chrome")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        JsonNode json = objectMapper.readTree(response);
        return json.get("accessToken").asText();
    }
}
