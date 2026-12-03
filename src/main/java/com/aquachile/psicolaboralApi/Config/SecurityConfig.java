package com.aquachile.psicolaboralApi.Config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.oauth2.server.resource.web.BearerTokenResolver;
import org.springframework.security.oauth2.server.resource.web.DefaultBearerTokenResolver;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, BearerTokenResolver resolver) throws Exception {
        http.cors(Customizer.withDefaults())
                .csrf(csrf -> csrf.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(a -> a
                        // ---- público ----
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/solicitudes").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/ofertas", "/api/ofertas/**").permitAll()
                        .requestMatchers("/auth/google/callback").permitAll()
// ---- evaluador ----
                        .requestMatchers("/api/google/**").hasRole("EVALUADOR")

// Disponibilidad pública
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/evaluadores/*/disponibilidad"
                        ).permitAll()

// ---- reclutador ----
                        .requestMatchers(
                                "/api/evaluadores/**",
                                "/api/usuarios/**",
                                "/api/candidatos/**",
                                "/api/solicitudes/**",
                                "/api/ofertas/**"
                        ).hasRole("RECLUTADOR")                        .anyRequest().authenticated())
                .oauth2ResourceServer(o -> o.bearerTokenResolver(resolver)
                        .jwt(j -> j.jwtAuthenticationConverter(convertidor())));

        return http.build();
    }

    private JwtAuthenticationConverter convertidor() {
        JwtGrantedAuthoritiesConverter roles = new JwtGrantedAuthoritiesConverter();
        roles.setAuthoritiesClaimName("rol");
        roles.setAuthorityPrefix("ROLE_");
        JwtAuthenticationConverter conv = new JwtAuthenticationConverter();
        conv.setJwtGrantedAuthoritiesConverter(roles);
        return conv;
    }

    @Bean
    public BearerTokenResolver bearerTokenResolver() {
        DefaultBearerTokenResolver porDefecto = new DefaultBearerTokenResolver();
        return request -> {
            String ruta = request.getRequestURI();
            boolean publico = ruta.equals("/api/auth/login")
                    || ruta.startsWith("/auth/google/callback")
                    || (HttpMethod.POST.matches(request.getMethod()) && ruta.equals("/api/solicitudes"))
                    || (HttpMethod.GET.matches(request.getMethod()) && ruta.startsWith("/api/ofertas"));
            return publico ? null : porDefecto.resolve(request);
        };
    }
}