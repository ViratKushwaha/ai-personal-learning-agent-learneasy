package com.kaggle.capstone.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.web.cors.CorsConfiguration;

import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
                // Disable CSRF for API-based app
                .csrf(csrf -> csrf.disable())

                // Allow Angular UI files under static/
                .authorizeHttpRequests(auth -> auth

                        // Allow static resources
                        .requestMatchers(
                                "/",
                                "/index.html",
                                "/*.js",
                                "/*.css",
                                "/assets/**"
                        ).permitAll()

                        // Allow SPA routes (Angular)
                        .requestMatchers(
                                "/dashboard",
                                "/courses",
                                "/sessions",
                                "/settings",
                                "/**/{path:^(?!api)(?!.*\\.).*$}"
                        ).permitAll()

                        // Allow login/signup APIs
                        .requestMatchers("/api/auth/login", "/api/auth/signup", "/api/auth/validate")
                        .permitAll()

                        // Allow health check / docs
                        .requestMatchers("/api/health", "/v3/api-docs/**", "/swagger-ui/**")
                        .permitAll()

                        // Everything under /api/** must be authenticated
                        .requestMatchers("/api/**").authenticated()
                )

                // Enable CORS (for Angular dev mode or local testing)
                .cors(cors -> cors.configurationSource(request -> {
                    CorsConfiguration config = new CorsConfiguration();
                    config.setAllowedOrigins(List.of("http://localhost:4200", "http://localhost:8080"));
                    config.setAllowedMethods(List.of("GET","POST","PUT","DELETE","OPTIONS"));
                    config.setAllowedHeaders(List.of("Authorization","Content-Type"));
                    config.setAllowCredentials(true);
                    return config;
                }))

                // Add JWT filter before authentication filter
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)

                // Disable default form login
                .formLogin(form -> form.disable());

        return http.build();
    }
}

