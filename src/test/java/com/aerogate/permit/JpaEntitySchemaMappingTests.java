package com.aerogate.permit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

import com.aerogate.permit.modules.industrialasset.model.IndustrialAsset;
import com.aerogate.permit.modules.industrialasset.model.enums.AssetCriticality;
import com.aerogate.permit.modules.maintenancepermit.model.MaintenancePermit;
import com.aerogate.permit.modules.maintenancepermit.model.enums.PermitStatus;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.PersistenceException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

/**
 * Verifies that the JPA entities match the Flyway-managed schema on H2:
 * UUID identifiers, string-mapped enums, NOT NULL columns, the foreign key
 * {@code fk_permit_asset} and the audit timestamps. Persistence is exercised
 * directly through the {@link EntityManager} because the Spring Data
 * repositories are not implemented yet.
 */
@SpringBootTest
@Transactional
class JpaEntitySchemaMappingTests {

    @PersistenceContext
    private EntityManager em;

    @Test
    void assetAndPermitRoundTripMatchesSchema() {
        IndustrialAsset asset = IndustrialAsset.builder()
                .assetCode("A-001")
                .name("Conveyor Pump")
                .plantCode("PLT-01")
                .criticality(AssetCriticality.HIGH)
                .build();

        MaintenancePermit permit = MaintenancePermit.builder()
                .permitCode("PRM-0001")
                .requestedBy("john.doe")
                .reason("Hydraulic leak repair")
                .estimatedHours(3)
                .status(PermitStatus.REQUESTED)
                .build();
        asset.addPermit(permit);

        // Forces the INSERTs against the real schema (NOT NULL, FK, enums, UUIDs)
        em.persist(asset);
        em.flush();

        assertThat(asset.getId()).isNotNull();
        assertThat(permit.getId()).isNotNull();
        assertThat(asset.isActive()).isTrue();
        assertThat(asset.getCreatedAt()).isNotNull();
        assertThat(permit.getCreatedAt()).isNotNull();
        assertThat(permit.getUpdatedAt()).isNotNull();

        // Enums must be stored as strings, not ordinals
        assertThat(em.createNativeQuery(
                        "SELECT criticality FROM industrial_assets WHERE asset_code = 'A-001'")
                .getSingleResult()).isEqualTo("HIGH");
        assertThat(em.createNativeQuery(
                        "SELECT status FROM maintenance_permits WHERE permit_code = 'PRM-0001'")
                .getSingleResult()).isEqualTo("REQUESTED");

        em.clear();

        IndustrialAsset reloadedAsset = em.find(IndustrialAsset.class, asset.getId());
        assertThat(reloadedAsset.getAssetCode()).isEqualTo("A-001");
        assertThat(reloadedAsset.getName()).isEqualTo("Conveyor Pump");
        assertThat(reloadedAsset.getPlantCode()).isEqualTo("PLT-01");
        assertThat(reloadedAsset.getCriticality()).isEqualTo(AssetCriticality.HIGH);
        assertThat(reloadedAsset.isActive()).isTrue();
        assertThat(reloadedAsset.getCreatedAt()).isCloseTo(Instant.now(), within(1, ChronoUnit.SECONDS));

        assertThat(reloadedAsset.getPermits()).hasSize(1);
        MaintenancePermit reloadedPermit = reloadedAsset.getPermits().get(0);
        assertThat(reloadedPermit.getPermitCode()).isEqualTo("PRM-0001");
        assertThat(reloadedPermit.getRequestedBy()).isEqualTo("john.doe");
        assertThat(reloadedPermit.getReason()).isEqualTo("Hydraulic leak repair");
        assertThat(reloadedPermit.getEstimatedHours()).isEqualTo(3);
        assertThat(reloadedPermit.getStatus()).isEqualTo(PermitStatus.REQUESTED);
        assertThat(reloadedPermit.getCreatedAt()).isCloseTo(Instant.now(), within(1, ChronoUnit.SECONDS));
        assertThat(reloadedPermit.getUpdatedAt()).isCloseTo(Instant.now(), within(1, ChronoUnit.SECONDS));
        assertThat(reloadedPermit.getAsset().getId()).isEqualTo(reloadedAsset.getId());
    }

    @Test
    void permitWithUnknownAssetViolatesForeignKey() {
        UUID unknownAssetId = UUID.randomUUID();
        assertThatThrownBy(() -> em.createNativeQuery(
                        """
                        INSERT INTO maintenance_permits
                            (permit_code, asset_id, requested_by, reason, estimated_hours, status, created_at, updated_at)
                        VALUES ('PRM-ORPHAN', ?1, 'john.doe', 'Orphan permit', 1, 'REQUESTED', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
                        """)
                .setParameter(1, unknownAssetId)
                .executeUpdate())
                .isInstanceOf(PersistenceException.class)
                .hasStackTraceContaining("FK_PERMIT_ASSET");
    }
}
