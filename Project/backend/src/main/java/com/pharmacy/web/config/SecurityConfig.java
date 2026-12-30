package com.pharmacy.web.config;

import com.pharmacy.web.security.CorrelationIdFilter;
import com.pharmacy.web.security.CustomAccessDeniedHandler;
import com.pharmacy.web.security.CustomAuthenticationEntryPoint;
import com.pharmacy.web.security.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final CorrelationIdFilter correlationIdFilter;
    private final CustomAuthenticationEntryPoint authenticationEntryPoint;
    private final CustomAccessDeniedHandler accessDeniedHandler;

    public SecurityConfig(
            JwtAuthenticationFilter jwtAuthenticationFilter,
            CorrelationIdFilter correlationIdFilter,
            CustomAuthenticationEntryPoint authenticationEntryPoint,
            CustomAccessDeniedHandler accessDeniedHandler) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.correlationIdFilter = correlationIdFilter;
        this.authenticationEntryPoint = authenticationEntryPoint;
        this.accessDeniedHandler = accessDeniedHandler;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler)
                )
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/login").permitAll()
                        .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                        .requestMatchers("/actuator/health", "/actuator/health/**", "/actuator/info").permitAll()
                        .requestMatchers("/actuator/**").hasRole("ADMIN")
                        .requestMatchers("/error").permitAll()
                        // Admin-only management, reports, staff, and audit
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        .requestMatchers("/api/dashboard/admin").hasRole("ADMIN")
                        .requestMatchers("/api/dashboard/reports").hasRole("ADMIN")
                        .requestMatchers("/api/dashboard/pharmacist").hasAnyRole("PHARMACIST", "ADMIN")
                        .requestMatchers("/api/dashboard/cashier").hasRole("CASHIER")
                        // Suppliers: Pharmacist can view; Admin manages create/update/deactivate/history
                        .requestMatchers(HttpMethod.GET, "/api/suppliers/*/history").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/suppliers/**").hasAnyRole("ADMIN", "PHARMACIST")
                        .requestMatchers(HttpMethod.POST, "/api/suppliers/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/suppliers/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PATCH, "/api/suppliers/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/suppliers/**").hasRole("ADMIN")
                        // Medicines: All authenticated read; Pharmacist/Admin add/edit; Admin-only deactivate/activate
                        .requestMatchers(HttpMethod.POST, "/api/medicines/**").hasAnyRole("ADMIN", "PHARMACIST")
                        .requestMatchers(HttpMethod.PUT, "/api/medicines/**").hasAnyRole("ADMIN", "PHARMACIST")
                        .requestMatchers(HttpMethod.PATCH, "/api/medicines/**").hasRole("ADMIN")
                        // Inventory, Purchases, Expiry & Adjustments (Admin + Pharmacist; Pharmacist requests medicines; Admin orders from supplier; PO receipt checkboxes Pharmacist-only)
                        .requestMatchers(HttpMethod.GET, "/api/batches/purchase-requests/**").hasAnyRole("ADMIN", "PHARMACIST")
                        .requestMatchers(HttpMethod.POST, "/api/batches/purchase-requests").hasRole("PHARMACIST")
                        .requestMatchers(HttpMethod.POST, "/api/batches/purchase-requests/*/reject").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/batches/purchase-orders/**").hasAnyRole("ADMIN", "PHARMACIST")
                        .requestMatchers(HttpMethod.POST, "/api/batches/purchase-orders/*/confirm-received").hasRole("PHARMACIST")
                        .requestMatchers(HttpMethod.POST, "/api/batches/purchase-orders").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PATCH, "/api/batches/purchase-orders/**").hasRole("PHARMACIST")
                        .requestMatchers(HttpMethod.POST, "/api/batches/quarantine").hasRole("PHARMACIST")
                        .requestMatchers(HttpMethod.POST, "/api/batches/*/declare-expired").hasRole("PHARMACIST")
                        .requestMatchers(HttpMethod.POST, "/api/batches/*/move-to-return").hasRole("ADMIN")
                        .requestMatchers("/api/batches/purchases/*/approve").hasRole("ADMIN")
                        .requestMatchers("/api/batches/adjustments/*/authorize").hasRole("ADMIN")
                        .requestMatchers("/api/batches/**").hasAnyRole("PHARMACIST", "ADMIN")
                        // Invoices: Cashier/Pharmacist/Admin create & view; Admin-only cancel & refund
                        .requestMatchers("/api/invoices/*/cancel").hasRole("ADMIN")
                        .requestMatchers("/api/invoices/*/refund").hasRole("ADMIN")
                        .requestMatchers("/api/invoices/**").hasAnyRole("CASHIER", "PHARMACIST", "ADMIN")
                        // Any other API requires authenticated user
                        .requestMatchers("/api/**").authenticated()
                        .anyRequest().permitAll()
                )
                .addFilterBefore(correlationIdFilter, UsernamePasswordAuthenticationFilter.class)
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOriginPatterns(List.of("*"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
        configuration.setAllowedHeaders(Arrays.asList("Authorization", "Content-Type", "X-Correlation-Id", "X-Requested-With", "Accept", "Origin"));
        configuration.setExposedHeaders(Arrays.asList("Authorization", "X-Correlation-Id"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
