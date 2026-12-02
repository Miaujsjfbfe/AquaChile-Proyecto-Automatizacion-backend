package com.aquachile.psicolaboralApi.EmailAPI;

import com.aquachile.psicolaboralApi.Dto.CorreoRequestDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class EmailService {

    @Value("${RESEND_API_KEY}")
    private String resendApiKey;

    @Value("${resend.from:AquaChile Psicolaboral <onboarding@resend.dev>}")
    private String resendFrom;

    private final RestClient restClient = RestClient.create();

    public String enviarCorreo(CorreoRequestDTO request) {
        Map<String, Object> body = new HashMap<>();
        body.put("from", resendFrom);
        body.put("to", List.of(request.getDestinatario()));
        body.put("subject", request.getAsunto());
        body.put("html", request.getHtml());

        return restClient.post()
                .uri("https://api.resend.com/emails")
                .header("Authorization", "Bearer " + resendApiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(String.class);
    }
}