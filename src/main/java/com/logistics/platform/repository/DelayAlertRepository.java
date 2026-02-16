package com.logistics.platform.repository;

import com.logistics.platform.entity.DelayAlert;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface DelayAlertRepository extends JpaRepository<DelayAlert, UUID> {

    Page<DelayAlert> findByShipmentId(UUID shipmentId, Pageable pageable);

    Page<DelayAlert> findByCompanyId(UUID companyId, Pageable pageable);

    Page<DelayAlert> findByCompanyIdAndResolved(UUID companyId, boolean resolved, Pageable pageable);

    long countByCompanyId(UUID companyId);

    long countByCompanyIdAndResolved(UUID companyId, boolean resolved);

    long countByResolved(boolean resolved);
}
