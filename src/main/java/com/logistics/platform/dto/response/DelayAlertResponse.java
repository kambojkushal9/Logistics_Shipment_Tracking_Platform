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
public class DelayAlertResponse {
    private UUID id;
    private UUID shipmentId;
    private String trackingNumber;
    private UUID companyId;
    private String companyName;
    private String reason;
    private boolean resolved;
    private LocalDateTime detectedAt;
    private LocalDateTime resolvedAt;
    private LocalDateTime createdAt;
}
