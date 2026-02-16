package com.logistics.platform.repository;

import com.logistics.platform.entity.Shipment;
import com.logistics.platform.entity.enums.ShipmentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ShipmentRepository extends JpaRepository<Shipment, UUID> {

        Optional<Shipment> findByTrackingNumber(String trackingNumber);

        Page<Shipment> findByCompanyId(UUID companyId, Pageable pageable);

        Page<Shipment> findByCurrentStatus(ShipmentStatus status, Pageable pageable);

        Page<Shipment> findByCompanyIdAndCurrentStatus(UUID companyId, ShipmentStatus status, Pageable pageable);

        long countByCompanyId(UUID companyId);

        long countByCurrentStatus(ShipmentStatus status);

        long countByCompanyIdAndCurrentStatus(UUID companyId, ShipmentStatus status);

        @Query("SELECT s FROM Shipment s WHERE s.currentStatus NOT IN :terminalStatuses " +
                        "AND s.estimatedDelivery < :now")
        List<Shipment> findOverdueShipments(
                        @Param("terminalStatuses") List<ShipmentStatus> terminalStatuses,
                        @Param("now") LocalDateTime now);

        @Query(value = "SELECT AVG(EXTRACT(EPOCH FROM (actual_delivery - created_at)) / 3600) " +
                        "FROM shipments WHERE actual_delivery IS NOT NULL", nativeQuery = true)
        Double findAverageDeliveryTimeHours();

        @Query(value = "SELECT AVG(EXTRACT(EPOCH FROM (actual_delivery - created_at)) / 3600) " +
                        "FROM shipments WHERE actual_delivery IS NOT NULL AND company_id = :companyId", nativeQuery = true)
        Double findAverageDeliveryTimeHoursByCompany(@Param("companyId") UUID companyId);
}
