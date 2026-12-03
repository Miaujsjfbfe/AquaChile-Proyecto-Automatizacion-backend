package com.aquachile.psicolaboralApi.Evaluacion;

import com.aquachile.psicolaboralApi.Dto.BloqueHorarioDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/evaluadores")
public class DisponibilidadController {

    private final DisponibilidadService service;

    @GetMapping("/{id}/disponibilidad")
    public List<BloqueHorarioDTO> disponibilidad(
            @PathVariable Integer id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return service.obtener(id, fecha);
    }
}