package com.logistics.platform.controller;

import com.logistics.platform.dto.response.DelayAlertResponse;
import com.logistics.platform.service.AlertService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/alerts")
@RequiredArgsConstructor
@Tag(name = "Alerts", description = "Delay alert management")
public class AlertController {

    private final AlertService alertService;

    @GetMapping
    @Operation(summary = "Get all alerts")
    public ResponseEntity<Page<DelayAlertResponse>> getAllAlerts(
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(alertService.getAllAlerts(pageable));
    }

    @GetMapping("/shipment/{shipmentId}")
    @Operation(summary = "Get alerts for a specific shipment")
    public ResponseEntity<Page<DelayAlertResponse>> getAlertsByShipment(
            @PathVariable UUID shipmentId,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(alertService.getAlertsByShipment(shipmentId, pageable));
    }

    @GetMapping("/company/{companyId}")
    @Operation(summary = "Get alerts for a specific company")
    public ResponseEntity<Page<DelayAlertResponse>> getAlertsByCompany(
            @PathVariable UUID companyId,
            @RequestParam(required = false) Boolean resolved,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(alertService.getAlertsByCompany(companyId, resolved, pageable));
    }

    @PatchMapping("/{alertId}/resolve")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERATIONS')")
    @Operation(summary = "Resolve a delay alert")
    public ResponseEntity<DelayAlertResponse> resolveAlert(@PathVariable UUID alertId) {
        return ResponseEntity.ok(alertService.resolveAlert(alertId));
    }
}
