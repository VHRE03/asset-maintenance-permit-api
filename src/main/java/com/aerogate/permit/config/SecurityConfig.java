package com.aerogate.permit.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Stateless security configuration for the Asset Maintenance Permit API.
 *
 * <p>Uses HTTP Basic authentication with three in-memory demo users backed by a
 * {@link BCryptPasswordEncoder}. No HTTP session is ever created (stateless API).</p>
 *
 * <p>Demo credentials (dev only, replace with a real identity provider later):</p>
 * <ul>
 *     <li>{@code viewer / viewer123} - role VIEWER (read-only)</li>
 *     <li>{@code engineer / engineer123} - role ENGINEER (read + write)</li>
 *     <li>{@code supervisor / supervisor123} - role SUPERVISOR (read + write + approvals)</li>
 * </ul>
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    public static final String ROLE_VIEWER = "VIEWER";
    public static final String ROLE_ENGINEER = "ENGINEER";
    public static final String ROLE_SUPERVISOR = "SUPERVISOR";

    private static final String VIEWER_USERNAME = "viewer";
    private static final String ENGINEER_USERNAME = "engineer";
    private static final String SUPERVISOR_USERNAME = "supervisor";

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // Stateless REST API: no CSRF token is used. This also keeps the H2 console usable.
                .csrf(AbstractHttpConfigurer::disable)
                // The H2 web console renders inside a frame, so same-origin framing must be allowed.
                .headers(headers -> headers.frameOptions(HeadersConfigurer.FrameOptionsConfig::sameOrigin))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // Public infrastructure endpoints
                        .requestMatchers("/actuator/health", "/actuator/health/**").permitAll()
                        .requestMatchers("/h2-console/**").permitAll()
                        .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll()
                        // Remaining actuator endpoints require elevated roles
                        .requestMatchers("/actuator/**").hasAnyRole(ROLE_ENGINEER, ROLE_SUPERVISOR)
                        // Business API: reads for every role, writes for ENGINEER and above
                        .requestMatchers(HttpMethod.GET, "/api/**")
                        .hasAnyRole(ROLE_VIEWER, ROLE_ENGINEER, ROLE_SUPERVISOR)
                        .requestMatchers("/api/**").hasAnyRole(ROLE_ENGINEER, ROLE_SUPERVISOR)
                        .anyRequest().authenticated())
                .httpBasic(Customizer.withDefaults());
        return http.build();
    }

    @Bean
    public UserDetailsService userDetailsService(PasswordEncoder passwordEncoder) {
        var viewer = User.withUsername(VIEWER_USERNAME)
                .password(passwordEncoder.encode("viewer123"))
                .roles(ROLE_VIEWER)
                .build();
        var engineer = User.withUsername(ENGINEER_USERNAME)
                .password(passwordEncoder.encode("engineer123"))
                .roles(ROLE_ENGINEER)
                .build();
        var supervisor = User.withUsername(SUPERVISOR_USERNAME)
                .password(passwordEncoder.encode("supervisor123"))
                .roles(ROLE_SUPERVISOR)
                .build();
        return new InMemoryUserDetailsManager(viewer, engineer, supervisor);
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
