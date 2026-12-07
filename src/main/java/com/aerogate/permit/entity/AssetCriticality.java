package com.aerogate.permit.entity;

/**
 * Operational criticality of an industrial asset.
 *
 * <p>Stored as a string in the {@code industrial_assets.criticality} column
 * (see {@code db/migration/V1__create_assets_and_permits.sql}) and intended to be
 * mapped with {@code @Enumerated(EnumType.STRING)} when the JPA entities are
 * implemented.</p>
 */
public enum AssetCriticality {

    /** Asset failure has no relevant operational impact. */
    LOW,

    /** Asset failure causes a limited, easily recoverable operational impact. */
    MEDIUM,

    /** Asset failure impacts plant throughput and requires prompt attention. */
    HIGH,

    /** Asset failure stops production or compromises safety. */
    CRITICAL
}
