package com.aquachile.psicolaboralApi.Candidato;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/candidatos")
@CrossOrigin(origins = "http://localhost:5173")
@RequiredArgsConstructor
public class CandidatoController {

    private final CandidatoService candidatoService;

    @GetMapping
    public ResponseEntity<List<Candidato>> listar() {
        return ResponseEntity.ok(candidatoService.listarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Candidato> obtenerPorId(@PathVariable Integer id) {
        return ResponseEntity.ok(candidatoService.obtenerPorId(id));
    }
}