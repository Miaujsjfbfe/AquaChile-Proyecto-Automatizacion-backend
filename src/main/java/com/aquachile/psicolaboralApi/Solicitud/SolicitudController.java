package com.aquachile.psicolaboralApi.Solicitud;

import com.aquachile.psicolaboralApi.Dto.SolicitudFormularioDTO;
import com.aquachile.psicolaboralApi.Dto.SolicitudResponseDTO;
import com.aquachile.psicolaboralApi.Enum.EstadoSolicitud;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
@RestController
@RequestMapping("/api/solicitudes")
@RequiredArgsConstructor
public class SolicitudController {
    private final SolicitudService service;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<SolicitudResponseDTO> crear(
            @Valid @RequestPart("datos") SolicitudFormularioDTO dto,
            @RequestPart("cv") MultipartFile cv) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(dto, cv));
    }

    @GetMapping
    public List<SolicitudResponseDTO> listar(
            @RequestParam(required = false) EstadoSolicitud estado,
            @RequestParam(required = false) String cargo) {
        return service.listar(estado, cargo);
    }

    @GetMapping("/{id}")
    public SolicitudResponseDTO obtener(@PathVariable Integer id) { return service.obtener(id); }

    @PatchMapping("/{id}/estado")
    public SolicitudResponseDTO cambiarEstado(@PathVariable Integer id,
                                              @RequestParam EstadoSolicitud estado) {
        return service.cambiarEstado(id, estado);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Integer id) { service.eliminar(id); }
}