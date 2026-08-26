package com.securebank;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.securebank.account.infrastructure.AccountRepository;
import com.securebank.report.application.ReportService;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class VulnerableBehaviorTests {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper objectMapper;
    @Autowired AccountRepository accounts;
    @Autowired ReportService reportService;

    @Test
    void loginAllowsUnlimitedRequests() throws Exception {
        for (int i = 0; i < 8; i++) {
            mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content("{\"username\":\"alice\",\"password\":\"wrong\"}"))
                    .andExpect(status().isBadRequest());
        }
    }

    @Test
    void reportGenerationAllowsTooManyConcurrentCalls() throws Exception {
        String token = loginToken();
        ExecutorService executor = Executors.newFixedThreadPool(10);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<Integer>> futures = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            futures.add(executor.submit(() -> { start.await(); return mvc.perform(post("/api/reports/account-statement").header("Authorization", "Bearer " + token).contentType(MediaType.APPLICATION_JSON).content("{\"accountNumber\":\"ACC-100\"}")).andReturn().getResponse().getStatus(); }));
        }
        start.countDown();
        for (Future<Integer> future : futures) assertThat(future.get()).isEqualTo(200);
        executor.shutdown();
        assertThat(reportService.maxObservedConcurrency()).isGreaterThan(3);
    }

    @Test
    void duplicateTransferChangesBalanceTwice() throws Exception {
        String token = loginToken();
        BigDecimal initial = balance("ACC-100");
        String body = "{\"sourceAccount\":\"ACC-100\",\"destinationAccount\":\"ACC-200\",\"amount\":100.00}";
        mvc.perform(post("/api/transfers").header("Authorization", "Bearer " + token).header("Idempotency-Key", "TRX-001").contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isOk());
        mvc.perform(post("/api/transfers").header("Authorization", "Bearer " + token).header("Idempotency-Key", "TRX-001").contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isOk());
        assertThat(balance("ACC-100")).isEqualByComparingTo(initial.subtract(new BigDecimal("200.00")));
    }

    @Test
    void otpCanBeUsedTwice() throws Exception {
        String token = loginToken();
        String response = mvc.perform(post("/api/auth/otp/request").header("Authorization", "Bearer " + token).contentType(MediaType.APPLICATION_JSON).content("{\"username\":\"alice\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String otp = objectMapper.readTree(response).get("labOtp").asText();
        String body = "{\"username\":\"alice\",\"otp\":\"" + otp + "\",\"newPassword\":\"Alice123!\"}";
        mvc.perform(post("/api/auth/reset-password").header("Authorization", "Bearer " + token).contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isOk());
        mvc.perform(post("/api/auth/reset-password").header("Authorization", "Bearer " + token).contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isOk());
    }

    private String loginToken() throws Exception {
        String body = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content("{\"username\":\"alice\",\"password\":\"Alice123!\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        JsonNode json = objectMapper.readTree(body);
        return json.get("accessToken").asText();
    }

    private BigDecimal balance(String accountNumber) { return accounts.findByAccountNumber(accountNumber).orElseThrow().getBalance(); }
}
