package com.mycompany.proyectofemjwt.security;

import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
@EnableMethodSecurity   // habilita @PreAuthorize
public class SecurityConfig {

    private final JwtFilter jwtFilter;

    public SecurityConfig(JwtFilter jwtFilter) {
        this.jwtFilter = jwtFilter;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                // ==== Público ====
                .requestMatchers(
                    "/", "/index.html", "/favicon.ico",
                    "/css/**", "/js/**", "/*.html"
                ).permitAll()
                .requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()

                // ==== Nómina: solo gerente o admin ====
                .requestMatchers("/api/nomina/**").hasAnyRole("GERENTE", "ADMIN")

                // ==== Tipos de préstamo: escritura solo admin, lectura autenticado ====
                .requestMatchers(HttpMethod.POST, "/api/tipos-prestamo/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT,  "/api/tipos-prestamo/**").hasRole("ADMIN")

                // ==== Empleados: escritura solo gerente/admin ====
                .requestMatchers(HttpMethod.POST,   "/api/empleados/**").hasAnyRole("GERENTE", "ADMIN")
                .requestMatchers(HttpMethod.PATCH,  "/api/empleados/**").hasAnyRole("GERENTE", "ADMIN")
                .requestMatchers(HttpMethod.PUT,    "/api/empleados/**").hasAnyRole("GERENTE", "ADMIN")

                // ==== Firmas: cualquier rol autenticado (regla fina en servicio) ====
                .requestMatchers("/api/firmas/**").hasAnyRole("EMPLEADO", "GERENTE", "ADMIN")

                // ==== Todo lo demás: autenticado ====
                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration cfg = new CorsConfiguration();
        cfg.setAllowedOriginPatterns(List.of("*"));
        cfg.setAllowedMethods(List.of("GET","POST","PUT","PATCH","DELETE","OPTIONS"));
        cfg.setAllowedHeaders(List.of("*"));
        cfg.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource src = new UrlBasedCorsConfigurationSource();
        src.registerCorsConfiguration("/**", cfg);
        return src;
    }
}