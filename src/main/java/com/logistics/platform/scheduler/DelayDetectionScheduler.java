package com.logistics.platform.scheduler;

import com.logistics.platform.entity.Shipment;
import com.logistics.platform.entity.enums.ShipmentStatus;
import com.logistics.platform.event.ShipmentStatusEvent;
import com.logistics.platform.repository.ShipmentRepository;
import com.logistics.platform.service.AlertService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DelayDetectionScheduler {

    private final ShipmentRepository shipmentRepository;
    private final AlertService alertService;
    private final ApplicationEventPublisher eventPublisher;

    /**
     * Runs every 15 minutes to detect overdue shipments.
     * A shipment is overdue if its estimatedDelivery has passed and it's not yet
     * DELIVERED or DELAYED.
     */
    @Scheduled(cron = "${app.delay-detection.cron}")
    @Transactional
    public void detectDelays() {
        log.info("Running delay detection job...");

        List<ShipmentStatus> terminalStatuses = List.of(ShipmentStatus.DELIVERED, ShipmentStatus.DELAYED);
        List<Shipment> overdueShipments = shipmentRepository.findOverdueShipments(
                terminalStatuses, LocalDateTime.now());

        for (Shipment shipment : overdueShipments) {
            ShipmentStatus previousStatus = shipment.getCurrentStatus();
            shipment.setCurrentStatus(ShipmentStatus.DELAYED);
            shipmentRepository.save(shipment);

            alertService.createAlert(shipment.getId(),
                    "Shipment exceeded estimated delivery time. " +
                            "Estimated: " + shipment.getEstimatedDelivery());

            eventPublisher.publishEvent(new ShipmentStatusEvent(
                    this, shipment.getId(), shipment.getTrackingNumber(),
                    previousStatus, ShipmentStatus.DELAYED, shipment.getCompany().getId()));

            log.warn("Shipment {} marked as DELAYED (was {})",
                    shipment.getTrackingNumber(), previousStatus);
        }

        log.info("Delay detection complete. {} shipments flagged.", overdueShipments.size());
    }
}
