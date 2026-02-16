package com.logistics.platform.event;

import com.logistics.platform.entity.enums.ShipmentStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.CacheManager;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class ShipmentEventListener {

    private final SimpMessagingTemplate messagingTemplate;
    private final CacheManager cacheManager;

    @EventListener
    @Async
    public void handleShipmentStatusChange(ShipmentStatusEvent event) {
        log.info("Shipment {} status changed: {} -> {}",
                event.getTrackingNumber(), event.getPreviousStatus(), event.getNewStatus());

        // Push real-time update via WebSocket
        Map<String, Object> payload = Map.of(
                "shipmentId", event.getShipmentId(),
                "trackingNumber", event.getTrackingNumber(),
                "previousStatus", event.getPreviousStatus().name(),
                "newStatus", event.getNewStatus().name(),
                "companyId", event.getCompanyId());
        messagingTemplate.convertAndSend("/topic/shipments", payload);
        messagingTemplate.convertAndSend("/topic/shipments/" + event.getShipmentId(), payload);

        // Invalidate analytics cache on status change
        var analyticsCache = cacheManager.getCache("analytics");
        if (analyticsCache != null) {
            analyticsCache.clear();
        }
    }
}
