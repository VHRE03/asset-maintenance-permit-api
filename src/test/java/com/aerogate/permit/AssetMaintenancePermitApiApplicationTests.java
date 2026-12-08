package com.aerogate.permit;

import static org.assertj.core.api.Assertions.assertThat;

import com.aerogate.permit.config.PermitPolicyProperties;
import com.aerogate.permit.modules.industrialasset.model.enums.AssetCriticality;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Smoke tests for the base skeleton: verifies that the Spring context boots,
 * Flyway applies the schema on H2, and the permit policy properties are bound.
 */
@SpringBootTest
class AssetMaintenancePermitApiApplicationTests {

    @Autowired
    private PermitPolicyProperties permitPolicyProperties;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void contextLoads() {
        // If this test passes, configuration, security, JPA, Flyway and H2 are wired correctly.
    }

    @Test
    void flywaySchemaIsApplied() {
        assertThat(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM industrial_assets", Integer.class)).isZero();
        assertThat(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM maintenance_permits", Integer.class)).isZero();
    }

    @Test
    void permitPolicyPropertiesAreBound() {
        assertThat(permitPolicyProperties.maxActivePermitsPerAsset()).isEqualTo(3);
        assertThat(permitPolicyProperties.maxPermitDurationDays()).isEqualTo(30);
        assertThat(permitPolicyProperties.expiry().defaultValidityDays()).isEqualTo(15);
        assertThat(permitPolicyProperties.expiry().gracePeriodDays()).isEqualTo(2);
        assertThat(permitPolicyProperties.requiresSupervisorApproval(AssetCriticality.CRITICAL)).isTrue();
        assertThat(permitPolicyProperties.requiresSupervisorApproval(AssetCriticality.LOW)).isFalse();
    }

    @Test
    void passwordEncoderIsBcryptBased() {
        String encoded = passwordEncoder.encode("viewer123");
        assertThat(encoded).startsWith("$2");
        assertThat(passwordEncoder.matches("viewer123", encoded)).isTrue();
    }
}
