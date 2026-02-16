package com.logistics.platform.event;

import com.logistics.platform.entity.enums.ShipmentStatus;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

import java.util.UUID;

@Getter
public class ShipmentStatusEvent extends ApplicationEvent {

    private final UUID shipmentId;
    private final String trackingNumber;
    private final ShipmentStatus previousStatus;
    private final ShipmentStatus newStatus;
    private final UUID companyId;

    public ShipmentStatusEvent(Object source, UUID shipmentId, String trackingNumber,
            ShipmentStatus previousStatus, ShipmentStatus newStatus,
            UUID companyId) {
        super(source);
        this.shipmentId = shipmentId;
        this.trackingNumber = trackingNumber;
        this.previousStatus = previousStatus;
        this.newStatus = newStatus;
        this.companyId = companyId;
    }
}
