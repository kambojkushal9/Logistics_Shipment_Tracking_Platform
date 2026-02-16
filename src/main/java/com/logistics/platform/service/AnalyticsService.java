package com.logistics.platform.service;

import com.logistics.platform.dto.response.AnalyticsResponse;
import com.logistics.platform.entity.enums.ShipmentStatus;
import com.logistics.platform.repository.DelayAlertRepository;
import com.logistics.platform.repository.ShipmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private final ShipmentRepository shipmentRepository;
    private final DelayAlertRepository delayAlertRepository;

    @Cacheable(value = "analytics", key = "'global'")
    @Transactional(readOnly = true)
    public AnalyticsResponse getGlobalAnalytics() {
        long total = shipmentRepository.count();
        long delivered = shipmentRepository.countByCurrentStatus(ShipmentStatus.DELIVERED);
        long delayed = shipmentRepository.countByCurrentStatus(ShipmentStatus.DELAYED);
        long inTransit = shipmentRepository.countByCurrentStatus(ShipmentStatus.IN_TRANSIT);
        long created = shipmentRepository.countByCurrentStatus(ShipmentStatus.CREATED);
        long pickedUp = shipmentRepository.countByCurrentStatus(ShipmentStatus.PICKED_UP);
        Double avgDeliveryTime = shipmentRepository.findAverageDeliveryTimeHours();
        long totalAlerts = delayAlertRepository.count();
        long unresolvedAlerts = delayAlertRepository.countByResolved(false);

        double onTimePercentage = total > 0 ? ((double) (delivered) / total) * 100 : 0;
        double delayedPercentage = total > 0 ? ((double) delayed / total) * 100 : 0;

        return AnalyticsResponse.builder()
                .totalShipments(total)
                .deliveredShipments(delivered)
                .delayedShipments(delayed)
                .inTransitShipments(inTransit)
                .createdShipments(created)
                .pickedUpShipments(pickedUp)
                .onTimePercentage(Math.round(onTimePercentage * 100.0) / 100.0)
                .delayedPercentage(Math.round(delayedPercentage * 100.0) / 100.0)
                .averageDeliveryTimeHours(avgDeliveryTime)
                .totalAlerts(totalAlerts)
                .unresolvedAlerts(unresolvedAlerts)
                .build();
    }

    @Cacheable(value = "analytics", key = "#companyId")
    @Transactional(readOnly = true)
    public AnalyticsResponse getCompanyAnalytics(UUID companyId) {
        long total = shipmentRepository.countByCompanyId(companyId);
        long delivered = shipmentRepository.countByCompanyIdAndCurrentStatus(companyId, ShipmentStatus.DELIVERED);
        long delayed = shipmentRepository.countByCompanyIdAndCurrentStatus(companyId, ShipmentStatus.DELAYED);
        long inTransit = shipmentRepository.countByCompanyIdAndCurrentStatus(companyId, ShipmentStatus.IN_TRANSIT);
        long created = shipmentRepository.countByCompanyIdAndCurrentStatus(companyId, ShipmentStatus.CREATED);
        long pickedUp = shipmentRepository.countByCompanyIdAndCurrentStatus(companyId, ShipmentStatus.PICKED_UP);
        Double avgDeliveryTime = shipmentRepository.findAverageDeliveryTimeHoursByCompany(companyId);
        long totalAlerts = delayAlertRepository.countByCompanyId(companyId);
        long unresolvedAlerts = delayAlertRepository.countByCompanyIdAndResolved(companyId, false);

        double onTimePercentage = total > 0 ? ((double) (delivered) / total) * 100 : 0;
        double delayedPercentage = total > 0 ? ((double) delayed / total) * 100 : 0;

        return AnalyticsResponse.builder()
                .totalShipments(total)
                .deliveredShipments(delivered)
                .delayedShipments(delayed)
                .inTransitShipments(inTransit)
                .createdShipments(created)
                .pickedUpShipments(pickedUp)
                .onTimePercentage(Math.round(onTimePercentage * 100.0) / 100.0)
                .delayedPercentage(Math.round(delayedPercentage * 100.0) / 100.0)
                .averageDeliveryTimeHours(avgDeliveryTime)
                .totalAlerts(totalAlerts)
                .unresolvedAlerts(unresolvedAlerts)
                .build();
    }
}
