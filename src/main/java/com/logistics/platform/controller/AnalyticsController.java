package com.logistics.platform.controller;

import com.logistics.platform.dto.response.AnalyticsResponse;
import com.logistics.platform.service.AnalyticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
@Tag(name = "Analytics", description = "Shipment analytics and KPIs")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @GetMapping
    @Operation(summary = "Get global analytics")
    public ResponseEntity<AnalyticsResponse> getGlobalAnalytics() {
        return ResponseEntity.ok(analyticsService.getGlobalAnalytics());
    }

    @GetMapping("/company/{companyId}")
    @Operation(summary = "Get analytics for a specific company")
    public ResponseEntity<AnalyticsResponse> getCompanyAnalytics(@PathVariable UUID companyId) {
        return ResponseEntity.ok(analyticsService.getCompanyAnalytics(companyId));
    }
}
