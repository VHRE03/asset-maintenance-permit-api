package com.aerogate.permit.modules.maintenancepermit.repository;

import com.aerogate.permit.modules.maintenancepermit.model.MaintenancePermit;
import com.aerogate.permit.modules.maintenancepermit.model.enums.PermitStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MaintenancePermitRepository extends JpaRepository<MaintenancePermit, UUID> {

    Optional<MaintenancePermit> findByPermitCode(String permitCode);

    List<MaintenancePermit> findByAsset_IdOrderByCreatedAtDesc(UUID assetId);

    @Query("""
            SELECT p FROM MaintenancePermit p
            JOIN FETCH p.asset a
            WHERE p.status = :status AND UPPER(a.plantCode) = UPPER(:plantCode)
            """)
    List<MaintenancePermit> findByStatusAndPlantWithAsset(
            @Param("status") PermitStatus status,
            @Param("plantCode") String plantCode
    );
}
