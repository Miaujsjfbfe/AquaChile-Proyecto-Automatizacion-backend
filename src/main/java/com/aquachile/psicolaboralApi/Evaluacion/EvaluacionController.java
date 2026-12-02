package com.aquachile.psicolaboralApi.Evaluacion;

import com.aquachile.psicolaboralApi.Dto.*;
import com.aquachile.psicolaboralApi.Enum.EstadoEvaluacion;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/evaluaciones")
@RequiredArgsConstructor
public class EvaluacionController {

    private final EvaluacionService service;

    // Lectura: ANALISTA y EVALUADOR
    @GetMapping
    public List<EvaluacionResponseDTO> listar(
            @RequestParam(required = false) EstadoEvaluacion estado,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
            @RequestParam(required = false) Integer evaluadorId) {
        return service.listar(estado, fecha, evaluadorId);
    }

    @GetMapping("/resumen")
    public Map<EstadoEvaluacion, Long> resumen() { return service.resumen(); }

    @GetMapping("/{id}")
    public EvaluacionResponseDTO obtener(@PathVariable Integer id) { return service.obtener(id); }

    // Escritura: solo ANALISTA (se impone con JWT en el siguiente paso)
    @PostMapping
    public ResponseEntity<EvaluacionResponseDTO> crear(@Valid @RequestBody EvaluacionRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(dto));
    }

    @PutMapping("/{id}")
    public EvaluacionResponseDTO actualizar(@PathVariable Integer id,
                                            @Valid @RequestBody EvaluacionUpdateDTO dto) {
        return service.actualizar(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Integer id) { service.eliminar(id); }
}
