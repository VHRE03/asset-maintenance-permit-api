package com.aerogate.permit;

import com.aerogate.permit.config.PermitPolicyProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

/**
 * Entry point of the Asset Maintenance Permit API.
 *
 * <p>This is the base skeleton of the service: it wires configuration, security,
 * global exception handling, H2 + Flyway and the base enums. The business layers
 * (controllers, services, entities, mappers, repositories and DTOs) are
 * intentionally not implemented yet.</p>
 */
@SpringBootApplication
@EnableConfigurationProperties(PermitPolicyProperties.class)
public class AssetMaintenancePermitApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(AssetMaintenancePermitApiApplication.class, args);
    }
}
