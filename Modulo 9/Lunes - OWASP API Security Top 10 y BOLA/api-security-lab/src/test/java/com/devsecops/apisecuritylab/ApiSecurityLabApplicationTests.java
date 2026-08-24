package com.devsecops.apisecuritylab;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class ApiSecurityLabApplicationTests {
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    private MockMvc mockMvc;

    @Test
    void aliceCanAuthenticate() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"alice\",\"password\":\"alice123\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.accessToken").isString())
            .andExpect(jsonPath("$.tokenType").value("Bearer"));
    }

    @Test
    void bobCanAuthenticate() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"bob\",\"password\":\"bob123\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.accessToken").isString())
            .andExpect(jsonPath("$.tokenType").value("Bearer"));
    }

    @Test
    void adminCanAuthenticate() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"admin\",\"password\":\"admin123\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.accessToken").isString())
            .andExpect(jsonPath("$.tokenType").value("Bearer"));
    }

    @Test
    void aliceCanReadOwnOrder() throws Exception {
        mockMvc.perform(get("/api/orders/10").header("Authorization", bearer(aliceToken())))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.ownerId").value(1001));
    }

    @Test
    void vulnerableEndpointAllowsAliceToReadBobsOrder() throws Exception {
        mockMvc.perform(get("/api/orders/11").header("Authorization", bearer(aliceToken())))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.ownerId").value(1002));
    }

    @Test
    void secureEndpointPreventsAliceFromReadingBobsOrder() throws Exception {
        mockMvc.perform(get("/api/orders/secure/11").header("Authorization", bearer(aliceToken())))
            .andExpect(status().isNotFound());
    }

    @Test
    void secureEndpointStillAllowsAliceToReadOwnOrder() throws Exception {
        mockMvc.perform(get("/api/orders/secure/10").header("Authorization", bearer(aliceToken())))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.ownerId").value(1001));
    }

    @Test
    void bobCanReadOwnOrderOnSecureEndpoint() throws Exception {
        mockMvc.perform(get("/api/orders/secure/11").header("Authorization", bearer(bobToken())))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.ownerId").value(1002));
    }

    @Test
    void vulnerablePutAllowsAliceToModifyBobsOrder() throws Exception {
        mockMvc.perform(put("/api/orders/11/shipping-address")
                .header("Authorization", bearer(aliceToken()))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"address\":\"Av. Ejemplo 123\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.ownerId").value(1002))
            .andExpect(jsonPath("$.shippingAddress").value("Av. Ejemplo 123"));
    }

    @Test
    void securePutPreventsAliceFromModifyingBobsOrder() throws Exception {
        mockMvc.perform(put("/api/orders/secure/11/shipping-address")
                .header("Authorization", bearer(aliceToken()))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"address\":\"Av. Bloqueada 999\"}"))
            .andExpect(status().isNotFound());
    }

    @Test
    void vulnerableDeleteAllowsAliceToDeleteBobsOrder() throws Exception {
        mockMvc.perform(delete("/api/orders/13").header("Authorization", bearer(aliceToken())))
            .andExpect(status().isNoContent());
    }

    @Test
    void secureDeletePreventsAliceFromDeletingBobsOrder() throws Exception {
        mockMvc.perform(delete("/api/orders/secure/13").header("Authorization", bearer(aliceToken())))
            .andExpect(status().isNotFound());
    }

    @Test
    void secureDeleteAllowsOwnerToDeleteOwnOrder() throws Exception {
        mockMvc.perform(delete("/api/orders/secure/12").header("Authorization", bearer(aliceToken())))
            .andExpect(status().isNoContent());
    }

    @Test
    void vulnerableNestedEndpointAddsIdsButNotSecurity() throws Exception {
        mockMvc.perform(get("/api/users/1001/orders/11").header("Authorization", bearer(aliceToken())))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.ownerId").value(1002));
    }

    @Test
    void secureNestedEndpointValidatesAuthenticatedUserAndOrderOwner() throws Exception {
        mockMvc.perform(get("/api/users/1001/orders/secure/11").header("Authorization", bearer(aliceToken())))
            .andExpect(status().isNotFound());
    }

    @Test
    void clientControlledUserIdIsNotTrustworthy() throws Exception {
        mockMvc.perform(get("/api/orders/11/client-trust?userId=1002").header("Authorization", bearer(aliceToken())))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.ownerId").value(1002));
    }

    @Test
    void vulnerableDocumentEndpointAllowsAliceToReadBobsDocument() throws Exception {
        mockMvc.perform(get("/api/documents/502").header("Authorization", bearer(aliceToken())))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.ownerId").value(1002));
    }

    @Test
    void secureDocumentEndpointPreventsAliceFromReadingBobsDocument() throws Exception {
        mockMvc.perform(get("/api/documents/secure/502").header("Authorization", bearer(aliceToken())))
            .andExpect(status().isNotFound());
    }

    @Test
    void normalUserCannotExecuteSecureAdminFunction() throws Exception {
        mockMvc.perform(delete("/api/admin/secure/users/1002").header("Authorization", bearer(aliceToken())))
            .andExpect(status().isForbidden());
    }

    @Test
    void vulnerableAdminFunctionAllowsNormalUser() throws Exception {
        mockMvc.perform(delete("/api/admin/users/1002").header("Authorization", bearer(aliceToken())))
            .andExpect(status().isNoContent());
    }

    @Test
    void adminCanExecuteSecureAdminFunction() throws Exception {
        mockMvc.perform(delete("/api/admin/secure/users/1002").header("Authorization", bearer(adminToken())))
            .andExpect(status().isNoContent());
    }

    @Test
    void vulnerableProfileExposesInternalProperties() throws Exception {
        mockMvc.perform(get("/api/profile/1001").header("Authorization", bearer(aliceToken())))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.passwordHash").value(containsString("alice123")))
            .andExpect(jsonPath("$.internalRiskScore").value(82));
    }

    @Test
    void secureProfileUsesPublicDto() throws Exception {
        mockMvc.perform(get("/api/profile/secure/1001").header("Authorization", bearer(aliceToken())))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1001))
            .andExpect(jsonPath("$.username").value("alice"))
            .andExpect(jsonPath("$.passwordHash").doesNotExist())
            .andExpect(jsonPath("$.internalRiskScore").doesNotExist())
            .andExpect(jsonPath("$.internalNotes").doesNotExist());
    }

    private String aliceToken() throws Exception {
        return login("alice", "alice123");
    }

    private String bobToken() throws Exception {
        return login("bob", "bob123");
    }

    private String adminToken() throws Exception {
        return login("admin", "admin123");
    }

    private String login(String username, String password) throws Exception {
        String response = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}"))
            .andExpect(status().isOk())
            .andReturn()
            .getResponse()
            .getContentAsString();
        JsonNode json = objectMapper.readTree(response);
        return json.get("accessToken").asText();
    }

    private String bearer(String token) {
        return "Bearer " + token;
    }
}
