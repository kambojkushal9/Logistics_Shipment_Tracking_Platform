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
public class TrackingEventResponse {
    private UUID id;
    private UUID shipmentId;
    private String status;
    private String location;
    private Double latitude;
    private Double longitude;
    private String notes;
    private LocalDateTime eventTime;
    private LocalDateTime createdAt;
}
