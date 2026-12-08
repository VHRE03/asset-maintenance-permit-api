package com.aerogate.permit.config;

import com.aerogate.permit.modules.industrialasset.model.enums.AssetCriticality;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.Set;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Immutable configuration for the permit business policies, bound from the
 * {@code permit.policy.*} property namespace.
 *
 * <p>Modeled as a Java {@code record} so the values cannot be mutated at runtime.
 * Validated at startup with {@link Validated}: the application refuses to boot
 * with an inconsistent policy configuration.</p>
 */
@Validated
@ConfigurationProperties(prefix = "permit.policy")
public record PermitPolicyProperties(
        /** Maximum number of permits in {@code APPROVED} state per industrial asset. */
        @Min(1) @Max(50) int maxActivePermitsPerAsset,
        /** Maximum allowed duration (in days) of a single permit. */
        @Min(1) @Max(365) int maxPermitDurationDays,
        /** Asset criticalities that always require supervisor approval. */
        @NotEmpty Set<AssetCriticality> criticalitiesRequiringSupervisorApproval,
        /** Expiry-related policy values. */
        @NotNull @Valid ExpiryPolicy expiry) {

    /** Defensive copy to keep the configuration truly immutable. */
    public PermitPolicyProperties {
        criticalitiesRequiringSupervisorApproval = criticalitiesRequiringSupervisorApproval == null
                ? Set.of()
                : Set.copyOf(criticalitiesRequiringSupervisorApproval);
    }

    /**
     * Expiry policy for approved permits.
     *
     * @param defaultValidityDays default validity window (in days) for an approved permit
     * @param gracePeriodDays     extra grace period (in days) after the validity window
     */
    public record ExpiryPolicy(
            @Min(1) @Max(180) int defaultValidityDays,
            @Min(0) int gracePeriodDays) {
    }

    /** Whether a permit for the given asset criticality requires supervisor approval. */
    public boolean requiresSupervisorApproval(AssetCriticality criticality) {
        return criticalitiesRequiringSupervisorApproval.contains(criticality);
    }
}
