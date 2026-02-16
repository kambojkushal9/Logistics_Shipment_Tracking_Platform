package com.logistics.platform.repository;

import com.logistics.platform.entity.TrackingEvent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface TrackingEventRepository extends JpaRepository<TrackingEvent, UUID> {

    List<TrackingEvent> findByShipmentIdOrderByEventTimeAsc(UUID shipmentId);

    Page<TrackingEvent> findByShipmentId(UUID shipmentId, Pageable pageable);
}
