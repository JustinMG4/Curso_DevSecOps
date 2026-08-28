package com.securetel.support.controller;

import com.securetel.support.dto.request.CreateCaseRequest;
import com.securetel.support.dto.response.CaseResponse;
import com.securetel.support.service.interfaces.CaseService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cases")
@RequiredArgsConstructor
public class CaseController {
    private final CaseService caseService;

    @GetMapping("/{caseId}")
    @PreAuthorize("hasAnyRole('AGENT','SUPERVISOR')")
    public ResponseEntity<CaseResponse> findById(@PathVariable Long caseId) {
        return ResponseEntity.ok(caseService.findById(caseId));
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('AGENT')")
    public ResponseEntity<List<CaseResponse>> findMyCases() {
        return ResponseEntity.ok(caseService.findMyCases());
    }

    @PostMapping
    @PreAuthorize("hasRole('AGENT')")
    public ResponseEntity<CaseResponse> create(@Valid @RequestBody CreateCaseRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(caseService.create(request));
    }
}
