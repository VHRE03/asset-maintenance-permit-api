package com.aerogate.permit.entity;

/**
 * Lifecycle status of a maintenance permit.
 *
 * <p>Stored as a string in the {@code maintenance_permits.status} column
 * (see {@code db/migration/V1__create_assets_and_permits.sql}) and intended to be
 * mapped with {@code @Enumerated(EnumType.STRING)} when the JPA entities are
 * implemented.</p>
 */
public enum PermitStatus {

    /** Permit created and waiting for review/approval. */
    REQUESTED,

    /** Permit approved and within its validity window. */
    APPROVED,

    /** Permit rejected by a supervisor. */
    REJECTED,

    /** Maintenance work finished and permit closed. */
    COMPLETED,

    /** Permit cancelled before completion. */
    CANCELLED
}
