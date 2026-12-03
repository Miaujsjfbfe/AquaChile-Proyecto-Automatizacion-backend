package com.aquachile.psicolaboralApi.Google;

import com.aquachile.psicolaboralApi.Config.UsuarioActual;
import com.aquachile.psicolaboralApi.Dto.EstadoGoogleDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.util.Map;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

@RestController
@RequiredArgsConstructor
public class GoogleAuthController {

    private final GoogleOAuthService service;

    @Value("${google.frontend-url}")
    private String frontendUrl;

    @GetMapping("/api/google/auth-url")
    public Map<String, String> authUrl(@AuthenticationPrincipal Jwt jwt) {
        return Map.of("url", service.urlAutorizacion(UsuarioActual.id(jwt)));
    }

    @GetMapping("/api/google/estado")
    public EstadoGoogleDTO estado(@AuthenticationPrincipal Jwt jwt) {
        return service.estado(UsuarioActual.id(jwt));
    }

    @DeleteMapping("/api/google/conexion")
    public ResponseEntity<Void> desconectar(@AuthenticationPrincipal Jwt jwt) {
        service.desconectar(UsuarioActual.id(jwt));
        return ResponseEntity.noContent().build();
    }

    // Google redirige el navegador aquí; no lleva token, debe quedar público
    @GetMapping("/auth/google/callback")
    public ResponseEntity<Void> callback(@RequestParam(required = false) String code,
                                         @RequestParam(required = false) String state,
                                         @RequestParam(required = false) String error) {
        String resultado = "error";
        if (error == null && code != null && state != null) {
            try {
                service.conectar(code, state);
                resultado = "ok";
            } catch (ResponseStatusException ex) {
                // se informa al front con ?google=error
            }
        }
        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create(frontendUrl + "/evaluador?google=" + resultado))
                .build();
    }
}