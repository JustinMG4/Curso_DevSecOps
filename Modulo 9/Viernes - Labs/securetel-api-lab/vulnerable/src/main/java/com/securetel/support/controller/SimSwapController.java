package com.securetel.support.controller;

import com.securetel.support.dto.request.CreateSimSwapRequest;
import com.securetel.support.dto.response.SimSwapResponse;
import com.securetel.support.service.interfaces.SimSwapService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/sim-swaps")
@RequiredArgsConstructor
public class SimSwapController {
    private final SimSwapService simSwapService;

    @PostMapping
    @PreAuthorize("hasRole('AGENT')")
    public ResponseEntity<SimSwapResponse> create(@Valid @RequestBody CreateSimSwapRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(simSwapService.create(request));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('AGENT','SUPERVISOR')")
    public ResponseEntity<SimSwapResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(simSwapService.findById(id));
    }

    // TODO-LAB-02-FUNCTION-AUTH:
    // Vulnerabilidad intencional:
    // Cualquier usuario autenticado puede ejecutar una operación exclusiva
    // de supervisores.
    // Corregir la autorización declarativa del endpoint.
    @PostMapping("/{id}/approve")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<SimSwapResponse> approve(@PathVariable Long id, @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey) {
        return ResponseEntity.ok(simSwapService.approve(id, idempotencyKey));
    }
}
