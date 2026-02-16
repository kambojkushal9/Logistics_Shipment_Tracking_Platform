package com.logistics.platform.service;

import com.logistics.platform.dto.request.CreateShipmentRequest;
import com.logistics.platform.dto.request.UpdateStatusRequest;
import com.logistics.platform.dto.response.ShipmentResponse;
import com.logistics.platform.entity.Company;
import com.logistics.platform.entity.Shipment;
import com.logistics.platform.entity.TrackingEvent;
import com.logistics.platform.entity.User;
import com.logistics.platform.entity.enums.ShipmentStatus;
import com.logistics.platform.event.ShipmentStatusEvent;
import com.logistics.platform.exception.BadRequestException;
import com.logistics.platform.exception.ResourceNotFoundException;
import com.logistics.platform.repository.CompanyRepository;
import com.logistics.platform.repository.ShipmentRepository;
import com.logistics.platform.repository.TrackingEventRepository;
import com.logistics.platform.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ShipmentService {

    private final ShipmentRepository shipmentRepository;
    private final CompanyRepository companyRepository;
    private final UserRepository userRepository;
    private final TrackingEventRepository trackingEventRepository;
    private final ApplicationEventPublisher eventPublisher;

    // Valid state transitions
    private static final Map<ShipmentStatus, Set<ShipmentStatus>> VALID_TRANSITIONS = Map.of(
            ShipmentStatus.CREATED, Set.of(ShipmentStatus.PICKED_UP, ShipmentStatus.DELAYED),
            ShipmentStatus.PICKED_UP, Set.of(ShipmentStatus.IN_TRANSIT, ShipmentStatus.DELAYED),
            ShipmentStatus.IN_TRANSIT, Set.of(ShipmentStatus.DELIVERED, ShipmentStatus.DELAYED),
            ShipmentStatus.DELAYED,
            Set.of(ShipmentStatus.IN_TRANSIT, ShipmentStatus.DELIVERED, ShipmentStatus.PICKED_UP));

    @Transactional
    public ShipmentResponse createShipment(CreateShipmentRequest request) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User currentUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Company company = companyRepository.findById(request.getCompanyId())
                .orElseThrow(() -> new ResourceNotFoundException("Company not found"));

        String trackingNumber = generateTrackingNumber();

        Shipment shipment = Shipment.builder()
                .trackingNumber(trackingNumber)
                .company(company)
                .createdBy(currentUser)
                .origin(request.getOrigin())
                .destination(request.getDestination())
                .currentStatus(ShipmentStatus.CREATED)
                .estimatedDelivery(request.getEstimatedDelivery())
                .weight(request.getWeight())
                .description(request.getDescription())
                .build();

        shipment = shipmentRepository.save(shipment);

        // Create initial tracking event
        TrackingEvent event = TrackingEvent.builder()
                .shipment(shipment)
                .status(ShipmentStatus.CREATED)
                .location(request.getOrigin())
                .eventTime(LocalDateTime.now())
                .notes("Shipment created")
                .build();
        trackingEventRepository.save(event);

        return mapToResponse(shipment);
    }

    @Transactional
    public ShipmentResponse updateShipmentStatus(UUID shipmentId, UpdateStatusRequest request) {
        Shipment shipment = shipmentRepository.findById(shipmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Shipment not found: " + shipmentId));

        ShipmentStatus newStatus;
        try {
            newStatus = ShipmentStatus.valueOf(request.getStatus().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Invalid status: " + request.getStatus());
        }

        ShipmentStatus currentStatus = shipment.getCurrentStatus();

        // Validate state transition
        if (currentStatus == ShipmentStatus.DELIVERED) {
            throw new BadRequestException("Cannot update status of a delivered shipment");
        }

        Set<ShipmentStatus> allowedNext = VALID_TRANSITIONS.get(currentStatus);
        if (allowedNext == null || !allowedNext.contains(newStatus)) {
            throw new BadRequestException(
                    String.format("Invalid status transition: %s -> %s", currentStatus, newStatus));
        }

        shipment.setCurrentStatus(newStatus);
        if (newStatus == ShipmentStatus.DELIVERED) {
            shipment.setActualDelivery(LocalDateTime.now());
        }

        shipment = shipmentRepository.save(shipment);

        // Create tracking event
        TrackingEvent trackingEvent = TrackingEvent.builder()
                .shipment(shipment)
                .status(newStatus)
                .location(request.getLocation())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .notes(request.getNotes())
                .eventTime(request.getEventTime() != null ? request.getEventTime() : LocalDateTime.now())
                .build();
        trackingEventRepository.save(trackingEvent);

        // Publish event
        eventPublisher.publishEvent(new ShipmentStatusEvent(
                this, shipment.getId(), shipment.getTrackingNumber(),
                currentStatus, newStatus, shipment.getCompany().getId()));

        return mapToResponse(shipment);
    }

    @Transactional(readOnly = true)
    public ShipmentResponse getShipmentById(UUID shipmentId) {
        Shipment shipment = shipmentRepository.findById(shipmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Shipment not found: " + shipmentId));
        return mapToResponse(shipment);
    }

    @Transactional(readOnly = true)
    public ShipmentResponse getShipmentByTrackingNumber(String trackingNumber) {
        Shipment shipment = shipmentRepository.findByTrackingNumber(trackingNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Shipment not found: " + trackingNumber));
        return mapToResponse(shipment);
    }

    @Transactional(readOnly = true)
    public Page<ShipmentResponse> getShipments(UUID companyId, ShipmentStatus status, Pageable pageable) {
        Page<Shipment> shipments;

        if (companyId != null && status != null) {
            shipments = shipmentRepository.findByCompanyIdAndCurrentStatus(companyId, status, pageable);
        } else if (companyId != null) {
            shipments = shipmentRepository.findByCompanyId(companyId, pageable);
        } else if (status != null) {
            shipments = shipmentRepository.findByCurrentStatus(status, pageable);
        } else {
            shipments = shipmentRepository.findAll(pageable);
        }

        return shipments.map(this::mapToResponse);
    }

    private String generateTrackingNumber() {
        return "LST-" + System.currentTimeMillis() + "-" +
                UUID.randomUUID().toString().substring(0, 4).toUpperCase();
    }

    private ShipmentResponse mapToResponse(Shipment shipment) {
        return ShipmentResponse.builder()
                .id(shipment.getId())
                .trackingNumber(shipment.getTrackingNumber())
                .companyId(shipment.getCompany().getId())
                .companyName(shipment.getCompany().getName())
                .createdByName(shipment.getCreatedBy().getFullName())
                .origin(shipment.getOrigin())
                .destination(shipment.getDestination())
                .currentStatus(shipment.getCurrentStatus().name())
                .estimatedDelivery(shipment.getEstimatedDelivery())
                .actualDelivery(shipment.getActualDelivery())
                .weight(shipment.getWeight())
                .description(shipment.getDescription())
                .createdAt(shipment.getCreatedAt())
                .updatedAt(shipment.getUpdatedAt())
                .build();
    }
}
