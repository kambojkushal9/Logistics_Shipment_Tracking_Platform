package com.logistics.platform.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShipmentResponse {
    private UUID id;
    private String trackingNumber;
    private UUID companyId;
    private String companyName;
    private String createdByName;
    private String origin;
    private String destination;
    private String currentStatus;
    private LocalDateTime estimatedDelivery;
    private LocalDateTime actualDelivery;
    private Double weight;
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
