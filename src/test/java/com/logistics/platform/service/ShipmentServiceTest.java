package com.logistics.platform.service;

import com.logistics.platform.dto.request.CreateShipmentRequest;
import com.logistics.platform.dto.request.UpdateStatusRequest;
import com.logistics.platform.dto.response.ShipmentResponse;
import com.logistics.platform.entity.Company;
import com.logistics.platform.entity.Shipment;
import com.logistics.platform.entity.User;
import com.logistics.platform.entity.enums.Role;
import com.logistics.platform.entity.enums.ShipmentStatus;
import com.logistics.platform.exception.BadRequestException;
import com.logistics.platform.exception.ResourceNotFoundException;
import com.logistics.platform.repository.CompanyRepository;
import com.logistics.platform.repository.ShipmentRepository;
import com.logistics.platform.repository.TrackingEventRepository;
import com.logistics.platform.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ShipmentServiceTest {

    @Mock
    private ShipmentRepository shipmentRepository;
    @Mock
    private CompanyRepository companyRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private TrackingEventRepository trackingEventRepository;
    @Mock
    private ApplicationEventPublisher eventPublisher;
    @InjectMocks
    private ShipmentService shipmentService;

    private Company company;
    private User user;
    private Shipment shipment;

    @BeforeEach
    void setUp() {
        company = Company.builder().id(UUID.randomUUID()).name("Test Co").build();
        user = User.builder().id(UUID.randomUUID()).email("test@test.com").fullName("Test").role(Role.OPERATIONS)
                .company(company).build();
        shipment = Shipment.builder()
                .id(UUID.randomUUID())
                .trackingNumber("LST-TEST-0001")
                .company(company)
                .createdBy(user)
                .origin("NYC")
                .destination("LA")
                .currentStatus(ShipmentStatus.CREATED)
                .build();

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("test@test.com", null));
    }

    @Test
    void updateStatus_shouldTransitionFromCreatedToPickedUp() {
        UpdateStatusRequest request = UpdateStatusRequest.builder().status("PICKED_UP").build();
        when(shipmentRepository.findById(shipment.getId())).thenReturn(Optional.of(shipment));
        when(shipmentRepository.save(any())).thenReturn(shipment);
        when(trackingEventRepository.save(any())).thenReturn(null);

        ShipmentResponse response = shipmentService.updateShipmentStatus(shipment.getId(), request);

        assertThat(response).isNotNull();
        verify(eventPublisher).publishEvent(any());
    }

    @Test
    void updateStatus_shouldRejectInvalidTransition() {
        UpdateStatusRequest request = UpdateStatusRequest.builder().status("DELIVERED").build();
        when(shipmentRepository.findById(shipment.getId())).thenReturn(Optional.of(shipment));

        assertThatThrownBy(() -> shipmentService.updateShipmentStatus(shipment.getId(), request))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Invalid status transition");
    }

    @Test
    void updateStatus_shouldRejectUpdateOnDelivered() {
        shipment.setCurrentStatus(ShipmentStatus.DELIVERED);
        UpdateStatusRequest request = UpdateStatusRequest.builder().status("IN_TRANSIT").build();
        when(shipmentRepository.findById(shipment.getId())).thenReturn(Optional.of(shipment));

        assertThatThrownBy(() -> shipmentService.updateShipmentStatus(shipment.getId(), request))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("delivered");
    }

    @Test
    void getShipmentById_shouldThrowWhenNotFound() {
        UUID randomId = UUID.randomUUID();
        when(shipmentRepository.findById(randomId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> shipmentService.getShipmentById(randomId))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void updateStatus_shouldAllowDelayedToInTransit() {
        shipment.setCurrentStatus(ShipmentStatus.DELAYED);
        UpdateStatusRequest request = UpdateStatusRequest.builder().status("IN_TRANSIT").build();
        when(shipmentRepository.findById(shipment.getId())).thenReturn(Optional.of(shipment));
        when(shipmentRepository.save(any())).thenReturn(shipment);
        when(trackingEventRepository.save(any())).thenReturn(null);

        ShipmentResponse response = shipmentService.updateShipmentStatus(shipment.getId(), request);
        assertThat(response).isNotNull();
    }
}
