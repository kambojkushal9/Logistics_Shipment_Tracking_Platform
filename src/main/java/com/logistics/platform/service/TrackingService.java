package com.logistics.platform.service;

import com.logistics.platform.dto.response.TrackingEventResponse;
import com.logistics.platform.entity.TrackingEvent;
import com.logistics.platform.repository.TrackingEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TrackingService {

    private final TrackingEventRepository trackingEventRepository;

    @Transactional(readOnly = true)
    public List<TrackingEventResponse> getTrackingHistory(UUID shipmentId) {
        List<TrackingEvent> events = trackingEventRepository
                .findByShipmentIdOrderByEventTimeAsc(shipmentId);

        return events.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private TrackingEventResponse mapToResponse(TrackingEvent event) {
        return TrackingEventResponse.builder()
                .id(event.getId())
                .shipmentId(event.getShipment().getId())
                .status(event.getStatus().name())
                .location(event.getLocation())
                .latitude(event.getLatitude())
                .longitude(event.getLongitude())
                .notes(event.getNotes())
                .eventTime(event.getEventTime())
                .createdAt(event.getCreatedAt())
                .build();
    }
}
