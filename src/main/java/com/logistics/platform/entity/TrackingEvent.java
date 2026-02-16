package com.logistics.platform.entity;

import com.logistics.platform.entity.enums.ShipmentStatus;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "tracking_events", indexes = {
    @Index(name = "idx_tracking_shipment", columnList = "shipment_id"),
    @Index(name = "idx_tracking_event_time", columnList = "eventTime")
})
@EntityListeners(AuditingEntityListener.class)
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TrackingEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shipment_id", nullable = false)
    private Shipment shipment;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ShipmentStatus status;

    private String location;

    private Double latitude;

    private Double longitude;

    private String notes;

    @Column(nullable = false)
    private LocalDateTime eventTime;

    @CreatedDate
    @Column(updatable = false)
    private LocalDateTime createdAt;
}
