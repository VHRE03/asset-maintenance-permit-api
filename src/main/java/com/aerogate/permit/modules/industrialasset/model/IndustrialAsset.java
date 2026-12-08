package com.aerogate.permit.modules.industrialasset.model;

import com.aerogate.permit.modules.industrialasset.model.enums.AssetCriticality;
import com.aerogate.permit.modules.maintenancepermit.model.MaintenancePermit;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "industrial_assets")
@Getter
@Setter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@EqualsAndHashCode(of = "assetCode")
@ToString(exclude = "permits")
public class IndustrialAsset {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "asset_code", nullable = false, unique = true, length = 32)
    private String assetCode;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(name = "plant_code", nullable = false, length = 24)
    private String plantCode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AssetCriticality criticality;

    @Column(nullable = false)
    @Builder.Default
    private boolean active = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @OneToMany(mappedBy = "asset", fetch = FetchType.LAZY, cascade = CascadeType.PERSIST)
    @Builder.Default
    private List<MaintenancePermit> permits = new ArrayList<>();

    public void addPermit(MaintenancePermit permit) {
        permits.add(permit);
        permit.setAsset(this);
    }

    @PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }
}
