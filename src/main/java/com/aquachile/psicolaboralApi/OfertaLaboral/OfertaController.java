package com.aquachile.psicolaboralApi.OfertaLaboral;

import com.aquachile.psicolaboralApi.Dto.OfertaRequestDTO;
import com.aquachile.psicolaboralApi.Dto.OfertaResponseDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ofertas")
@RequiredArgsConstructor
public class OfertaController {
    private final OfertaService service;

    @GetMapping public List<OfertaResponseDTO> listar() { return service.listarTodas(); }
    @GetMapping("/{id}") public OfertaResponseDTO obtener(@PathVariable Integer id) { return service.obtener(id); }

    @PostMapping
    public ResponseEntity<OfertaResponseDTO> crear(@Valid @RequestBody OfertaRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(dto));
    }

    @PutMapping("/{id}")
    public OfertaResponseDTO actualizar(@PathVariable Integer id, @Valid @RequestBody OfertaRequestDTO dto) {
        return service.actualizar(id, dto);
    }

    @PatchMapping("/{id}/publicar")   public OfertaResponseDTO publicar(@PathVariable Integer id)   { return service.publicar(id, true); }
    @PatchMapping("/{id}/despublicar") public OfertaResponseDTO despublicar(@PathVariable Integer id) { return service.publicar(id, false); }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Integer id) { service.eliminar(id); }
}