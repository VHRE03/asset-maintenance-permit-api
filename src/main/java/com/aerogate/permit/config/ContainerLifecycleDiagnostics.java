package com.aerogate.permit.config;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.time.Instant;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;

/**
 * Infrastructure diagnostics that trace the Spring container lifecycle and
 * demonstrate prototype bean resolution with {@link ObjectProvider}.
 *
 * <p>Useful during the first increments to verify that the application context
 * starts and shuts down cleanly (startup/shutdown hooks) and to inspect how
 * prototype-scoped beans are created lazily, one instance per resolution.</p>
 */
@Slf4j
@RequiredArgsConstructor
@Configuration
public class ContainerLifecycleDiagnostics {

    /** Immutable value object describing a single probe instance. */
    @Getter
    @Builder
    @ToString
    @EqualsAndHashCode
    public static class LifecycleProbe {

        private final String name;
        private final Instant createdAt;
    }

    /** Lazy provider: the prototype bean is NOT created at injection time. */
    private final ObjectProvider<LifecycleProbe> lifecycleProbeProvider;

    /** Prototype-scoped probe: a fresh instance is created on every resolution. */
    @Bean
    @Scope("prototype")
    public LifecycleProbe lifecycleProbe() {
        return LifecycleProbe.builder()
                .name("container-lifecycle-probe")
                .createdAt(Instant.now())
                .build();
    }

    /** Startup hook: logs when the application context has been initialized. */
    @PostConstruct
    void onContainerStartup() {
        log.info("[LIFECYCLE] Spring container starting - lifecycle diagnostics enabled");
        // The prototype probe is intentionally NOT resolved here: its @Bean factory
        // method lives on this same configuration class, so creating it while this
        // bean is still initializing would cause a circular reference. Resolve it
        // lazily through newProbe() once the context is fully refreshed.
    }

    /** Shutdown hook: logs when the application context is being closed. */
    @PreDestroy
    void onContainerShutdown() {
        log.info("[LIFECYCLE] Spring container shutting down - lifecycle diagnostics released");
    }

    /** Helper returning a brand-new probe instance on every call (prototype semantics). */
    public LifecycleProbe newProbe() {
        return lifecycleProbeProvider.getObject();
    }
}
