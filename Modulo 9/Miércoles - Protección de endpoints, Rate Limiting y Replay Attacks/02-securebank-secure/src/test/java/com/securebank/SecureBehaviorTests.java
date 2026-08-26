package com.securebank;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.securebank.account.infrastructure.AccountRepository;
import com.securebank.report.application.ReportService;
import com.securebank.security.replay.TemporarySecurityStore;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class SecureBehaviorTests {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper objectMapper;
    @Autowired AccountRepository accounts;
    @Autowired ReportService reportService;

    @Test
    void loginReturns429AfterLimit() throws Exception {
        for (int i = 0; i < 5; i++) {
            mvc.perform(post("/api/auth/login").with(request -> { request.setRemoteAddr("10.0.0.50"); return request; }).contentType(MediaType.APPLICATION_JSON).content("{\"username\":\"alice\",\"password\":\"wrong\"}"))
                    .andExpect(status().isBadRequest());
        }
        mvc.perform(post("/api/auth/login").with(request -> { request.setRemoteAddr("10.0.0.50"); return request; }).contentType(MediaType.APPLICATION_JSON).content("{\"username\":\"alice\",\"password\":\"wrong\"}"))
                .andExpect(status().isTooManyRequests());
    }

    @Test
    void reportsNeverExceedConfiguredConcurrency() throws Exception {
        String token = loginToken("10.0.0.1", "Alice123!");
        ExecutorService executor = Executors.newFixedThreadPool(10);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<Integer>> futures = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            futures.add(executor.submit(() -> { start.await(); return mvc.perform(post("/api/reports/account-statement").header("Authorization", "Bearer " + token).contentType(MediaType.APPLICATION_JSON).content("{\"accountNumber\":\"ACC-100\"}")).andReturn().getResponse().getStatus(); }));
        }
        start.countDown();
        List<Integer> statuses = new ArrayList<>();
        for (Future<Integer> future : futures) statuses.add(future.get());
        executor.shutdown();
        assertThat(reportService.maxObservedConcurrency()).isLessThanOrEqualTo(3);
        assertThat(statuses).contains(429);
    }

    @Test
    void sameIdempotencyKeyDoesNotDuplicateTransfer() throws Exception {
        String token = loginToken("10.0.0.2", "Alice123!");
        BigDecimal initial = balance("ACC-100");
        String body = "{\"sourceAccount\":\"ACC-100\",\"destinationAccount\":\"ACC-200\",\"amount\":100.00}";
        String first = mvc.perform(post("/api/transfers").header("Authorization", "Bearer " + token).header("Idempotency-Key", "TRX-001").contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String second = mvc.perform(post("/api/transfers").header("Authorization", "Bearer " + token).header("Idempotency-Key", "TRX-001").contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        assertThat(objectMapper.readTree(second).get("transactionId").asText()).isEqualTo(objectMapper.readTree(first).get("transactionId").asText());
        assertThat(balance("ACC-100")).isEqualByComparingTo(initial.subtract(new BigDecimal("100.00")));
    }

    @Test
    void sameIdempotencyKeyWithDifferentBodyReturns409() throws Exception {
        String token = loginToken("10.0.0.3", "Alice123!");
        mvc.perform(post("/api/transfers").header("Authorization", "Bearer " + token).header("Idempotency-Key", "TRX-002").contentType(MediaType.APPLICATION_JSON).content("{\"sourceAccount\":\"ACC-100\",\"destinationAccount\":\"ACC-200\",\"amount\":10.00}"))
                .andExpect(status().isOk());
        mvc.perform(post("/api/transfers").header("Authorization", "Bearer " + token).header("Idempotency-Key", "TRX-002").contentType(MediaType.APPLICATION_JSON).content("{\"sourceAccount\":\"ACC-100\",\"destinationAccount\":\"ACC-200\",\"amount\":20.00}"))
                .andExpect(status().isConflict());
    }

    @Test
    void otpCannotBeUsedTwice() throws Exception {
        String token = loginToken("10.0.0.4", "Alice123!");
        String response = mvc.perform(post("/api/auth/otp/request").header("Authorization", "Bearer " + token).contentType(MediaType.APPLICATION_JSON).content("{\"username\":\"alice\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String otp = objectMapper.readTree(response).get("labOtp").asText();
        String body = "{\"username\":\"alice\",\"otp\":\"" + otp + "\",\"newPassword\":\"Alice123!\"}";
        mvc.perform(post("/api/auth/reset-password").header("Authorization", "Bearer " + token).contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isOk());
        mvc.perform(post("/api/auth/reset-password").header("Authorization", "Bearer " + token).contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isBadRequest());
    }

    @Test
    void expiredOtpIsRejected() throws Exception {
        String token = loginToken("10.0.0.6", "Alice123!");
        String body = "{\"username\":\"alice\",\"otp\":\"000000\",\"newPassword\":\"Alice123!\"}";
        mvc.perform(post("/api/auth/reset-password").header("Authorization", "Bearer " + token).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void reusedNonceIsRejectedAndOldTimestampIsRejected() throws Exception {
        String token = loginToken("10.0.0.5", "Alice123!");
        String nonce = UUID.randomUUID().toString();
        String now = Instant.now().toString();
        String body = "{\"accountNumber\":\"ACC-300\",\"alias\":\"Payroll\"}";
        mvc.perform(post("/api/beneficiaries").header("Authorization", "Bearer " + token).header("X-Nonce", nonce).header("X-Timestamp", now).contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isOk());
        mvc.perform(post("/api/beneficiaries").header("Authorization", "Bearer " + token).header("X-Nonce", nonce).header("X-Timestamp", now).contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isConflict());
        mvc.perform(post("/api/beneficiaries").header("Authorization", "Bearer " + token).header("X-Nonce", UUID.randomUUID().toString()).header("X-Timestamp", Instant.now().minusSeconds(120).toString()).contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isConflict());
    }

    private String loginToken(String ip, String password) throws Exception {
        String body = mvc.perform(post("/api/auth/login").with(request -> { request.setRemoteAddr(ip); return request; }).contentType(MediaType.APPLICATION_JSON).content("{\"username\":\"alice\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        JsonNode json = objectMapper.readTree(body);
        return json.get("accessToken").asText();
    }

    private BigDecimal balance(String accountNumber) { return accounts.findByAccountNumber(accountNumber).orElseThrow().getBalance(); }

    @TestConfiguration
    static class StoreConfig {
        @Bean @Primary TemporarySecurityStore temporarySecurityStore() { return new InMemoryTemporarySecurityStore(); }
    }

    static class InMemoryTemporarySecurityStore implements TemporarySecurityStore {
        private final Map<String, String> values = new ConcurrentHashMap<>();
        public void put(String key, String value, Duration ttl) { values.put(key, value); }
        public Optional<String> getAndDelete(String key) { return Optional.ofNullable(values.remove(key)); }
        public boolean setIfAbsent(String key, String value, Duration ttl) { return values.putIfAbsent(key, value) == null; }
    }
}
