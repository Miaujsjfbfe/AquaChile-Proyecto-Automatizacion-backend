package com.aquachile.psicolaboralApi.EmailAPI;

import com.aquachile.psicolaboralApi.Dto.CorreoRequestDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/correos")
@RequiredArgsConstructor
public class EmailController {

    private final EmailService emailService;

    @PostMapping("/enviar")
    public ResponseEntity<String> enviar(@RequestBody CorreoRequestDTO request) {
        String respuesta = emailService.enviarCorreo(request);
        return ResponseEntity.ok(respuesta);
    }
}