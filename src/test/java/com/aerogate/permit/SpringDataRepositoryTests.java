package com.aerogate.permit;

import static org.assertj.core.api.Assertions.assertThat;

import com.aerogate.permit.modules.industrialasset.model.IndustrialAsset;
import com.aerogate.permit.modules.industrialasset.model.enums.AssetCriticality;
import com.aerogate.permit.modules.industrialasset.repository.AssetRepository;
import com.aerogate.permit.modules.maintenancepermit.model.MaintenancePermit;
import com.aerogate.permit.modules.maintenancepermit.model.enums.PermitStatus;
import com.aerogate.permit.modules.maintenancepermit.repository.MaintenancePermitRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

/**
 * Verifies the Spring Data repositories against the Flyway-managed H2 schema:
 * derived queries, case-insensitive lookups, {@code @EntityGraph} fetching and
 * custom JPQL with a fetch join.
 */
@SpringBootTest
@Transactional
class SpringDataRepositoryTests {

    @Autowired
    private AssetRepository assetRepository;

    @Autowired
    private MaintenancePermitRepository permitRepository;

    @PersistenceContext
    private EntityManager em;

    @Test
    void assetRepositoryQueriesWork() {
        IndustrialAsset active = assetRepository.save(IndustrialAsset.builder()
                .assetCode("A-001").name("Conveyor Pump").plantCode("PLT-01")
                .criticality(AssetCriticality.HIGH)
                .build());
        assetRepository.save(IndustrialAsset.builder()
                .assetCode("A-002").name("Packaging Robot").plantCode("PLT-02")
                .criticality(AssetCriticality.LOW)
                .build());
        assetRepository.save(IndustrialAsset.builder()
                .assetCode("A-003").name("Retired Press").plantCode("PLT-01")
                .criticality(AssetCriticality.MEDIUM)
                .active(false)
                .build());

        permitRepository.save(MaintenancePermit.builder()
                .permitCode("PRM-0001").asset(active).requestedBy("john.doe")
                .reason("Hydraulic leak repair").estimatedHours(3)
                .status(PermitStatus.REQUESTED)
                .createdAt(Instant.now().minusSeconds(60))
                .build());

        assertThat(assetRepository.findByAssetCode("A-001")).isPresent();
        assertThat(assetRepository.existsByAssetCode("A-001")).isTrue();
        assertThat(assetRepository.existsByAssetCode("A-999")).isFalse();

        // IgnoreCase + active filter: A-003 is inactive and must be excluded
        assertThat(assetRepository.findByPlantCodeIgnoreCaseAndActiveTrue("plt-01"))
                .extracting(IndustrialAsset::getAssetCode)
                .containsExactly("A-001");
        assertThat(assetRepository.findByPlantCodeIgnoreCaseAndActiveTrue("PLT-01"))
                .extracting(IndustrialAsset::getAssetCode)
                .containsExactly("A-001");

        em.clear();

        // @EntityGraph: the permits collection must arrive preloaded with the assets
        assertThat(assetRepository.findAllWithPermitsByCriticality(AssetCriticality.HIGH))
                .singleElement().satisfies(asset -> {
                    assertThat(asset.getAssetCode()).isEqualTo("A-001");
                    assertThat(asset.getPermits())
                            .extracting(MaintenancePermit::getPermitCode)
                            .containsExactly("PRM-0001");
                });
    }

    @Test
    void maintenancePermitRepositoryQueriesWork() {
        IndustrialAsset assetOne = assetRepository.save(IndustrialAsset.builder()
                .assetCode("A-101").name("Conveyor Pump").plantCode("PLT-01")
                .criticality(AssetCriticality.HIGH)
                .build());
        IndustrialAsset assetTwo = assetRepository.save(IndustrialAsset.builder()
                .assetCode("A-102").name("Cooling Unit").plantCode("PLT-02")
                .criticality(AssetCriticality.MEDIUM)
                .build());

        permitRepository.saveAll(List.of(
                MaintenancePermit.builder()
                        .permitCode("PRM-1001").asset(assetOne).requestedBy("john.doe")
                        .reason("Hydraulic leak repair").estimatedHours(2).status(PermitStatus.REQUESTED)
                        .createdAt(Instant.now().minusSeconds(60))
                        .build(),
                MaintenancePermit.builder()
                        .permitCode("PRM-1002").asset(assetOne).requestedBy("jane.doe")
                        .reason("Belt replacement").estimatedHours(5).status(PermitStatus.APPROVED)
                        .createdAt(Instant.now().minusSeconds(30))
                        .build(),
                MaintenancePermit.builder()
                        .permitCode("PRM-1003").asset(assetTwo).requestedBy("john.doe")
                        .reason("Filter swap").estimatedHours(1).status(PermitStatus.REQUESTED)
                        .createdAt(Instant.now().minusSeconds(10))
                        .build()));

        assertThat(permitRepository.findByPermitCode("PRM-1002"))
                .hasValueSatisfying(permit -> {
                    assertThat(permit.getStatus()).isEqualTo(PermitStatus.APPROVED);
                    assertThat(permit.getAsset().getAssetCode()).isEqualTo("A-101");
                });

        // Derived query over the FK (asset.id) ordered by created_at DESC
        assertThat(permitRepository.findByAsset_IdOrderByCreatedAtDesc(assetOne.getId()))
                .extracting(MaintenancePermit::getPermitCode)
                .containsExactly("PRM-1002", "PRM-1001");

        // Custom JPQL with JOIN FETCH + case-insensitive plant filter
        assertThat(permitRepository.findByStatusAndPlantWithAsset(PermitStatus.REQUESTED, "plt-01"))
                .singleElement().satisfies(permit -> {
                    assertThat(permit.getPermitCode()).isEqualTo("PRM-1001");
                    assertThat(permit.getAsset().getPlantCode()).isEqualTo("PLT-01");
                });
        assertThat(permitRepository.findByStatusAndPlantWithAsset(PermitStatus.REQUESTED, "PLT-02"))
                .singleElement().satisfies(permit ->
                        assertThat(permit.getPermitCode()).isEqualTo("PRM-1003"));
        assertThat(permitRepository.findByStatusAndPlantWithAsset(PermitStatus.APPROVED, "plt-01"))
                .singleElement().satisfies(permit ->
                        assertThat(permit.getPermitCode()).isEqualTo("PRM-1002"));
    }
}
