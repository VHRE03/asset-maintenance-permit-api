# Asset Maintenance Permit API — Base Skeleton

Base skeleton (skeleton only, **no business layers yet**) of the **Asset Maintenance Permit API**:
Spring Boot 3.4+ / Java 21, backed by an **H2** database with **Flyway** migrations.

> The business layers (`controller`, `service`, `entity`, `mapper`, `repository`, `dto`) are
> intentionally **not implemented** yet — only the base enums `AssetCriticality` and
> `PermitStatus` exist.

## Stack

| Concern     | Technology                                                            |
|-------------|-----------------------------------------------------------------------|
| Language    | Java 21 (`--release 21`)                                              |
| Framework   | Spring Boot 3.4.x (Web, Data JPA, Validation, Security, Actuator)     |
| Database    | H2 — in-memory by default, file mode in the `prod` profile            |
| Migrations  | Flyway (`classpath:db/migration`)                                     |
| API docs    | springdoc-openapi (Swagger UI)                                        |
| Utilities   | Lombok                                                                |

## Getting started

```bash
./mvnw spring-boot:run
```

The default profile is `dev`. To run with another profile:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=prod
```

Run the smoke tests:

```bash
./mvnw test
```

## URLs (dev profile)

| URL                                  | Description        |
|--------------------------------------|--------------------|
| http://localhost:8080/h2-console     | H2 web console     |
| http://localhost:8080/swagger-ui.html| Swagger UI         |
| http://localhost:8080/v3/api-docs    | OpenAPI JSON       |
| http://localhost:8080/actuator/health| Health endpoint    |

H2 console login: JDBC URL `jdbc:h2:mem:permitdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE`,
user `sa`, empty password.

## Demo users (HTTP Basic, in-memory)

| Username   | Password      | Role       |
|------------|---------------|------------|
| viewer     | viewer123     | VIEWER     |
| engineer   | engineer123   | ENGINEER   |
| supervisor | supervisor123 | SUPERVISOR |

## Business policies (`permit.policy.*`)

Bound to the immutable record `PermitPolicyProperties` (validated at startup):

- `max-active-permits-per-asset`: 3
- `max-permit-duration-days`: 30
- `criticalities-requiring-supervisor-approval`: HIGH, CRITICAL
- `expiry.default-validity-days`: 15
- `expiry.grace-period-days`: 2

## Project layout

```
asset-maintenance-permit-api/
├── pom.xml
├── src/main/java/com/aerogate/permit/
│   ├── AssetMaintenancePermitApiApplication.java   # entry point
│   ├── config/                                     # PermitPolicyProperties, SecurityConfig, lifecycle diagnostics
│   ├── controller/                                 # TODO: REST controllers (base packages, may move under modules/)
│   ├── dto/                                        # TODO: request/response records
│   ├── exception/                                  # domain exceptions + GlobalExceptionHandler (RFC 7807)
│   ├── mapper/                                     # TODO: entity <-> DTO mappers
│   ├── service/                                    # TODO: domain services
│   └── modules/
│       ├── industrialasset/
│       │   ├── model/                              # IndustrialAsset entity + AssetCriticality enum
│       │   └── repository/                         # AssetRepository
│       └── maintenancepermit/
│           ├── model/                              # MaintenancePermit entity + PermitStatus enum
│           └── repository/                         # MaintenancePermitRepository
├── src/main/resources/
│   ├── application.yml / -dev / -prod
│   └── db/migration/V1__create_assets_and_permits.sql
└── src/test/java/com/aerogate/permit/              # context smoke tests
```

## Next steps

1. **[Inc 3]** Switch `spring.jpa.hibernate.ddl-auto` from `none` to `validate`
   (the JPA entities and the Spring Data repositories already exist under
   `modules/*` and are verified against the schema).
2. Implement mappers and DTO records.
3. Implement the permit workflow services enforcing `permit.policy.*`.
4. Implement the REST controllers (roles already configured in `SecurityConfig`).
