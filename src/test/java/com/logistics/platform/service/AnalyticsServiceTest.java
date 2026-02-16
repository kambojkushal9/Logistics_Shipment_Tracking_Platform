package com.logistics.platform.service;

import com.logistics.platform.dto.response.AnalyticsResponse;
import com.logistics.platform.entity.enums.ShipmentStatus;
import com.logistics.platform.repository.DelayAlertRepository;
import com.logistics.platform.repository.ShipmentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AnalyticsServiceTest {

    @Mock
    private ShipmentRepository shipmentRepository;
    @Mock
    private DelayAlertRepository delayAlertRepository;
    @InjectMocks
    private AnalyticsService analyticsService;

    @Test
    void getGlobalAnalytics_shouldComputeCorrectPercentages() {
        when(shipmentRepository.count()).thenReturn(100L);
        when(shipmentRepository.countByCurrentStatus(ShipmentStatus.DELIVERED)).thenReturn(60L);
        when(shipmentRepository.countByCurrentStatus(ShipmentStatus.DELAYED)).thenReturn(15L);
        when(shipmentRepository.countByCurrentStatus(ShipmentStatus.IN_TRANSIT)).thenReturn(20L);
        when(shipmentRepository.countByCurrentStatus(ShipmentStatus.CREATED)).thenReturn(3L);
        when(shipmentRepository.countByCurrentStatus(ShipmentStatus.PICKED_UP)).thenReturn(2L);
        when(shipmentRepository.findAverageDeliveryTimeHours()).thenReturn(36.5);
        when(delayAlertRepository.count()).thenReturn(20L);
        when(delayAlertRepository.countByResolved(false)).thenReturn(5L);

        AnalyticsResponse response = analyticsService.getGlobalAnalytics();

        assertThat(response.getTotalShipments()).isEqualTo(100);
        assertThat(response.getDeliveredShipments()).isEqualTo(60);
        assertThat(response.getOnTimePercentage()).isEqualTo(60.0);
        assertThat(response.getDelayedPercentage()).isEqualTo(15.0);
        assertThat(response.getAverageDeliveryTimeHours()).isEqualTo(36.5);
        assertThat(response.getUnresolvedAlerts()).isEqualTo(5);
    }

    @Test
    void getGlobalAnalytics_shouldHandleZeroShipments() {
        when(shipmentRepository.count()).thenReturn(0L);
        when(shipmentRepository.countByCurrentStatus(any())).thenReturn(0L);
        when(shipmentRepository.findAverageDeliveryTimeHours()).thenReturn(null);
        when(delayAlertRepository.count()).thenReturn(0L);
        when(delayAlertRepository.countByResolved(false)).thenReturn(0L);

        AnalyticsResponse response = analyticsService.getGlobalAnalytics();

        assertThat(response.getTotalShipments()).isEqualTo(0);
        assertThat(response.getOnTimePercentage()).isEqualTo(0);
        assertThat(response.getAverageDeliveryTimeHours()).isNull();
    }
}
