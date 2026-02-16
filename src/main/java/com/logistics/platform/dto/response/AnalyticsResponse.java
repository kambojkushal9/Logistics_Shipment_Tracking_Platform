package com.logistics.platform.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnalyticsResponse implements Serializable {
    private long totalShipments;
    private long deliveredShipments;
    private long delayedShipments;
    private long inTransitShipments;
    private long createdShipments;
    private long pickedUpShipments;
    private double onTimePercentage;
    private double delayedPercentage;
    private Double averageDeliveryTimeHours;
    private long totalAlerts;
    private long unresolvedAlerts;
}
