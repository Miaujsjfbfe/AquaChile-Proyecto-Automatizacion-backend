package com.aquachile.psicolaboralApi.OfertaLaboral;

import com.aquachile.psicolaboralApi.Dto.OfertaResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/public/ofertas")
@RequiredArgsConstructor
public class OfertaPublicController {
    private final OfertaService service;

    @GetMapping
    public List<OfertaResponseDTO> listar(@RequestParam(required = false) String q,
                                          @RequestParam(required = false) String categoria) {
        return service.listarPublicas(q, categoria);
    }

    @GetMapping("/{id}")
    public OfertaResponseDTO detalle(@PathVariable Integer id) { return service.obtenerPublica(id); }
}