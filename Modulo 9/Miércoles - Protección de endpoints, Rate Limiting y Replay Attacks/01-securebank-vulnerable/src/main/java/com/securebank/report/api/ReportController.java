package com.securebank.report.api;

import com.securebank.report.api.dto.*;
import com.securebank.report.application.ReportService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reports")
public class ReportController {
    private final ReportService reportService;
    public ReportController(ReportService reportService) { this.reportService = reportService; }
    @PreAuthorize("hasAuthority('SCOPE_reports.generate')")
    @PostMapping("/account-statement")
    public ResponseEntity<ReportResponse> accountStatement(@Valid @RequestBody ReportRequest request) {
        return ResponseEntity.ok(reportService.generate(request));
    }
}
