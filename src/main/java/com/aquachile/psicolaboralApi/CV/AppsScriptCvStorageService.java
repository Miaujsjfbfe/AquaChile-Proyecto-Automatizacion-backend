package com.aquachile.psicolaboralApi.CV;

import com.aquachile.psicolaboralApi.Dto.CvGuardado;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import java.util.*;


@Service
public class AppsScriptCvStorageService implements CvStorageService {

    private final HttpClient http = HttpClient.newBuilder()
            .followRedirects(HttpClient.Redirect.NORMAL)
            .connectTimeout(Duration.ofSeconds(15))
            .build();
    private final ObjectMapper mapper;
    private final String url;
    private final String token;

    public AppsScriptCvStorageService(ObjectMapper mapper,
                                      @Value("${drive.script-url}") String url,
                                      @Value("${drive.script-token}") String token) {
        this.mapper = mapper;
        this.url = url;
        this.token = token;
    }

    @Override
    public CvGuardado guardar(MultipartFile cv, String nombrePostulante) {
        try {
            Map<String, Object> body = Map.of(
                    "action", "upload",
                    "token", token,
                    "candidateName", nombrePostulante,
                    "folderSuffix", UUID.randomUUID().toString(),
                    "fileName", "cv.pdf",
                    "mimeType", "application/pdf",
                    "fileBase64", Base64.getEncoder().encodeToString(cv.getBytes()));
            JsonNode r = enviar(body);
            return new CvGuardado(r.get("folderId").asText(), r.get("fileId").asText());
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "No se pudo guardar el CV");
        }
    }

    @Override
    public byte[] leer(String archivoId) {
        JsonNode r = enviar(Map.of("action", "download", "token", token, "fileId", archivoId));
        return Base64.getDecoder().decode(r.get("fileBase64").asText());
    }

    private JsonNode enviar(Map<String, Object> body) {
        try {
            HttpRequest req = HttpRequest.newBuilder(URI.create(url))
                    .timeout(Duration.ofSeconds(60))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(body)))
                    .build();
            HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString());
            JsonNode json = mapper.readTree(res.body());
            if (!"success".equals(json.path("status").asText()))
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                        "Drive respondió con error: " + json.path("message").asText("desconocido"));
            return json;
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "No se pudo contactar a Drive");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Solicitud a Drive interrumpida");
        }
    }
}
