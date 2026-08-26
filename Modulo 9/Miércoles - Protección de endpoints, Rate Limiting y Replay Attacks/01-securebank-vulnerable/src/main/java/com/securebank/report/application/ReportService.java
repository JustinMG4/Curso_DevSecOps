package com.securebank.report.application;

import com.securebank.account.application.AccountService;
import com.securebank.config.ReportProperties;
import com.securebank.report.api.dto.*;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class ReportService {
    private static final Logger log = LoggerFactory.getLogger(ReportService.class);
    private final AccountService accountService;
    private final ReportProperties properties;
    private final AtomicInteger activeReports = new AtomicInteger();
    private final AtomicInteger maxObserved = new AtomicInteger();
    public ReportService(AccountService accountService, ReportProperties properties) { this.accountService = accountService; this.properties = properties; }
    public ReportResponse generate(ReportRequest request) {
        // TODO-WED-02: La generacion de reportes no tiene limite de concurrencia. Una rafaga puede consumir todos los recursos disponibles.
        accountService.ownedAccount(request.accountNumber());
        String requestId = UUID.randomUUID().toString();
        int active = activeReports.incrementAndGet();
        maxObserved.accumulateAndGet(active, Math::max);
        log.info("REPORT_START requestId={} active={}", requestId, active);
        try {
            Thread.sleep(properties.simulatedDelay().toMillis());
            return new ReportResponse(requestId, request.accountNumber(), "GENERATED", Instant.now());
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Report interrupted", ex);
        } finally {
            int remaining = activeReports.decrementAndGet();
            log.info("REPORT_END requestId={} active={}", requestId, remaining);
        }
    }
    public int maxObservedConcurrency() { return maxObserved.get(); }
}
