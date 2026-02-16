package com.logistics.platform.service;

import com.logistics.platform.dto.response.DelayAlertResponse;
import com.logistics.platform.entity.DelayAlert;
import com.logistics.platform.entity.Shipment;
import com.logistics.platform.exception.ResourceNotFoundException;
import com.logistics.platform.repository.DelayAlertRepository;
import com.logistics.platform.repository.ShipmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AlertService {

    private final DelayAlertRepository delayAlertRepository;
    private final ShipmentRepository shipmentRepository;

    @Transactional
    public DelayAlertResponse createAlert(UUID shipmentId, String reason) {
        Shipment shipment = shipmentRepository.findById(shipmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Shipment not found: " + shipmentId));

        DelayAlert alert = DelayAlert.builder()
                .shipment(shipment)
                .company(shipment.getCompany())
                .reason(reason)
                .resolved(false)
                .detectedAt(LocalDateTime.now())
                .build();

        alert = delayAlertRepository.save(alert);
        log.info("Created delay alert for shipment {}: {}", shipment.getTrackingNumber(), reason);

        return mapToResponse(alert);
    }

    @Transactional
    public DelayAlertResponse resolveAlert(UUID alertId) {
        DelayAlert alert = delayAlertRepository.findById(alertId)
                .orElseThrow(() -> new ResourceNotFoundException("Alert not found: " + alertId));

        alert.setResolved(true);
        alert.setResolvedAt(LocalDateTime.now());
        alert = delayAlertRepository.save(alert);

        return mapToResponse(alert);
    }

    @Transactional(readOnly = true)
    public Page<DelayAlertResponse> getAlertsByShipment(UUID shipmentId, Pageable pageable) {
        return delayAlertRepository.findByShipmentId(shipmentId, pageable)
                .map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public Page<DelayAlertResponse> getAlertsByCompany(UUID companyId, Boolean resolved, Pageable pageable) {
        if (resolved != null) {
            return delayAlertRepository.findByCompanyIdAndResolved(companyId, resolved, pageable)
                    .map(this::mapToResponse);
        }
        return delayAlertRepository.findByCompanyId(companyId, pageable)
                .map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public Page<DelayAlertResponse> getAllAlerts(Pageable pageable) {
        return delayAlertRepository.findAll(pageable)
                .map(this::mapToResponse);
    }

    private DelayAlertResponse mapToResponse(DelayAlert alert) {
        return DelayAlertResponse.builder()
                .id(alert.getId())
                .shipmentId(alert.getShipment().getId())
                .trackingNumber(alert.getShipment().getTrackingNumber())
                .companyId(alert.getCompany().getId())
                .companyName(alert.getCompany().getName())
                .reason(alert.getReason())
                .resolved(alert.isResolved())
                .detectedAt(alert.getDetectedAt())
                .resolvedAt(alert.getResolvedAt())
                .createdAt(alert.getCreatedAt())
                .build();
    }
}
