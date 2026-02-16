package com.logistics.platform.controller;

import com.logistics.platform.dto.response.TrackingEventResponse;
import com.logistics.platform.service.TrackingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/tracking")
@RequiredArgsConstructor
@Tag(name = "Tracking", description = "Shipment tracking events")
public class TrackingController {

    private final TrackingService trackingService;

    @GetMapping("/{shipmentId}")
    @Operation(summary = "Get tracking history for a shipment")
    public ResponseEntity<List<TrackingEventResponse>> getTrackingHistory(@PathVariable UUID shipmentId) {
        return ResponseEntity.ok(trackingService.getTrackingHistory(shipmentId));
    }
}
