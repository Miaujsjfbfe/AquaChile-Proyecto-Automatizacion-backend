package com.aquachile.psicolaboralApi.Google;

import com.aquachile.psicolaboralApi.Dto.EstadoGoogleDTO;
import com.aquachile.psicolaboralApi.Enum.Rol;
import com.aquachile.psicolaboralApi.Usuario.Usuario;
import com.aquachile.psicolaboralApi.Usuario.UsuarioRepository;
import com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeFlow;
import com.google.api.client.googleapis.auth.oauth2.GoogleTokenResponse;
import com.google.api.client.http.HttpTransport;
import com.google.api.client.json.JsonFactory;
import com.google.api.services.calendar.CalendarScopes;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import java.util.List;

@Service
public class GoogleOAuthService {

    private static final List<String> SCOPES = List.of(
            CalendarScopes.CALENDAR_EVENTS, CalendarScopes.CALENDAR_FREEBUSY, "openid", "email");
    private static final long VIGENCIA_STATE_SEG = 600;

    private final HttpTransport transport;
    private final JsonFactory json;
    private final UsuarioRepository usuarioRepo;
    private final String clientId;
    private final String clientSecret;
    private final String redirectUri;

    public GoogleOAuthService(HttpTransport transport, JsonFactory json, UsuarioRepository usuarioRepo,
                              @Value("${google.client-id}") String clientId,
                              @Value("${google.client-secret}") String clientSecret,
                              @Value("${google.redirect-uri}") String redirectUri) {
        this.transport = transport;
        this.json = json;
        this.usuarioRepo = usuarioRepo;
        this.clientId = clientId;
        this.clientSecret = clientSecret;
        this.redirectUri = redirectUri;
    }

    private GoogleAuthorizationCodeFlow flow() {
        return new GoogleAuthorizationCodeFlow.Builder(transport, json, clientId, clientSecret, SCOPES)
                .setAccessType("offline")
                .build();
    }

    public String urlAutorizacion(Integer evaluadorId) {
        obtenerEvaluador(evaluadorId);
        return flow().newAuthorizationUrl()
                .setRedirectUri(redirectUri)
                .setState(firmarState(evaluadorId))
                .set("prompt", "consent")      // fuerza que Google entregue el refresh token
                .build();
    }

    @Transactional
    public void conectar(String code, String state) {
        Usuario u = obtenerEvaluador(validarState(state));
        try {
            GoogleTokenResponse t = flow().newTokenRequest(code).setRedirectUri(redirectUri).execute();
            if (t.getRefreshToken() == null)
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Google no entregó el permiso de acceso continuo; vuelve a intentarlo");
            u.setGoogleRefreshToken(t.getRefreshToken());
            u.setGoogleEmail(t.getIdToken() != null ? t.parseIdToken().getPayload().getEmail() : null);
            usuarioRepo.save(u);
        } catch (IOException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "No se pudo completar la conexión con Google");
        }
    }

    @Transactional(readOnly = true)
    public EstadoGoogleDTO estado(Integer evaluadorId) {
        Usuario u = obtenerEvaluador(evaluadorId);
        boolean conectado = u.getGoogleRefreshToken() != null && !u.getGoogleRefreshToken().isBlank();
        return new EstadoGoogleDTO(conectado, u.getGoogleEmail());
    }

    @Transactional
    public void desconectar(Integer evaluadorId) {
        Usuario u = obtenerEvaluador(evaluadorId);
        u.setGoogleRefreshToken(null);
        u.setGoogleEmail(null);
        usuarioRepo.save(u);
    }

    // ---------- helpers ----------

    private Usuario obtenerEvaluador(Integer id) {
        Usuario u = usuarioRepo.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado con id: " + id));
        if (u.getRol() != Rol.EVALUADOR)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El usuario no tiene rol de evaluador");
        return u;
    }

    private String firmarState(Integer evaluadorId) {
        String payload = evaluadorId + ":" + (Instant.now().getEpochSecond() + VIGENCIA_STATE_SEG);
        Base64.Encoder enc = Base64.getUrlEncoder().withoutPadding();
        return enc.encodeToString(payload.getBytes(StandardCharsets.UTF_8)) + "." + enc.encodeToString(hmac(payload));
    }

    private Integer validarState(String state) {
        try {
            String[] partes = state.split("\\.");
            String payload = new String(Base64.getUrlDecoder().decode(partes[0]), StandardCharsets.UTF_8);
            if (!MessageDigest.isEqual(hmac(payload), Base64.getUrlDecoder().decode(partes[1])))
                throw new IllegalArgumentException("firma inválida");
            String[] datos = payload.split(":");
            if (Long.parseLong(datos[1]) < Instant.now().getEpochSecond())
                throw new IllegalArgumentException("expirado");
            return Integer.valueOf(datos[0]);
        } catch (RuntimeException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Solicitud de conexión inválida o expirada");
        }
    }

    private byte[] hmac(String datos) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(clientSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return mac.doFinal(datos.getBytes(StandardCharsets.UTF_8));
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException(ex);
        }
    }
}