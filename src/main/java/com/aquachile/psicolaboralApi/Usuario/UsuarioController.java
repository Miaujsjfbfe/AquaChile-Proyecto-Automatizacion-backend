package com.aquachile.psicolaboralApi.Usuario;

import com.aquachile.psicolaboralApi.Dto.UsuarioCreateDTO;
import com.aquachile.psicolaboralApi.Dto.UsuarioResponseDTO;
import com.aquachile.psicolaboralApi.Dto.UsuarioUpdateDTO;
import com.aquachile.psicolaboralApi.Enum.Rol;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
public class UsuarioController {
    private final UsuarioService service;

    @GetMapping
    public List<UsuarioResponseDTO> listar(@RequestParam(required = false) Rol rol) { return service.listar(rol); }

    @GetMapping("/{id}")
    public UsuarioResponseDTO obtener(@PathVariable Integer id) { return service.obtener(id); }

    @PostMapping
    public ResponseEntity<UsuarioResponseDTO> crear(@Valid @RequestBody UsuarioCreateDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(dto));
    }

    @PutMapping("/{id}")
    public UsuarioResponseDTO actualizar(@PathVariable Integer id, @Valid @RequestBody UsuarioUpdateDTO dto) {
        return service.actualizar(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Integer id) { service.eliminar(id); }
}
