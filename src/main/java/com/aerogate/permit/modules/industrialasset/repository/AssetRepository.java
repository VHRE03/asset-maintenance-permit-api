package com.aerogate.permit.modules.industrialasset.repository;

import com.aerogate.permit.modules.industrialasset.model.IndustrialAsset;
import com.aerogate.permit.modules.industrialasset.model.enums.AssetCriticality;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AssetRepository extends JpaRepository<IndustrialAsset, UUID> {

    Optional<IndustrialAsset> findByAssetCode(String assetCode);

    boolean existsByAssetCode(String assetCode);

    List<IndustrialAsset> findByPlantCodeIgnoreCaseAndActiveTrue(String plantCode);

    @EntityGraph(attributePaths = "permits")
    @Query("SELECT a FROM IndustrialAsset a WHERE a.criticality = :criticality")
    List<IndustrialAsset> findAllWithPermitsByCriticality(@Param("criticality") AssetCriticality criticality);
}
