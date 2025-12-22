package com.project.fcm.club_service.configs;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import java.util.List;

@Configuration
@EnableWebSecurity

@RequiredArgsConstructor
public class SecurityConfig {

    @Autowired
    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .cors(Customizer.withDefaults())
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth

                        // === For DataInitializer
                        .requestMatchers(HttpMethod.GET, "/clubs/*/members/data/*").permitAll()
                        .requestMatchers(HttpMethod.GET, "/clubs/name/*").permitAll()

                        // ===== CLUB UPDATE & DELETE =====
                        .requestMatchers(HttpMethod.PUT, "/clubs/**").authenticated()
                        .requestMatchers(HttpMethod.DELETE, "/clubs/*").hasAuthority("ADMIN")

                        // ===== CLUB MEMBER MANAGEMENT=====
                        .requestMatchers(HttpMethod.GET, "/clubs/*/members/is-president/*").permitAll()
                        .requestMatchers("/clubs/{clubId}/members/**").authenticated()

                        // === CREATE CLUB PROPOSAL ===
                        .requestMatchers(HttpMethod.POST, "/clubs/create").authenticated()
                        .requestMatchers(HttpMethod.GET, "/clubs/create/**").authenticated()
                        .requestMatchers(HttpMethod.PUT, "/clubs/create/**/approve").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/clubs/create/**/reject").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/clubs/create/**").authenticated()

                        // ===== MEMBER MANAGEMENT =====

                        // ===== PUBLIC ROUTES =====
                        .anyRequest().permitAll())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((request, response, authException) -> {
                            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                            response.setContentType("application/json");
                            response.getWriter().write("{\"error\": \"Unauthorized\"}");
                        }))
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of("http://localhost:666"));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}