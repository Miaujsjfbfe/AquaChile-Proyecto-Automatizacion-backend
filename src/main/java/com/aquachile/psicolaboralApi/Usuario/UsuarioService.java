package com.aquachile.psicolaboralApi.Usuario;

import com.aquachile.psicolaboralApi.Dto.UsuarioCreateDTO;
import com.aquachile.psicolaboralApi.Dto.UsuarioResponseDTO;
import com.aquachile.psicolaboralApi.Dto.UsuarioUpdateDTO;
import com.aquachile.psicolaboralApi.Enum.Rol;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UsuarioService {
    private final UsuarioRepository repo;
    private final PasswordEncoder encoder;

    @Transactional(readOnly = true)
    public List<UsuarioResponseDTO> listar(Rol rol) {
        return (rol == null ? repo.findAll() : repo.findByRol(rol)).stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public UsuarioResponseDTO obtener(Integer id) { return toDto(buscar(id)); }

    @Transactional
    public UsuarioResponseDTO crear(UsuarioCreateDTO dto) {
        String email = dto.email().trim().toLowerCase();
        if (repo.existsByEmail(email))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un usuario con ese correo");
        Usuario u = new Usuario();
        u.setNombre(dto.nombre().trim());
        u.setEmail(email);
        u.setPassword(encoder.encode(dto.password()));
        u.setRol(dto.rol());
        return toDto(repo.save(u));
    }

    @Transactional
    public UsuarioResponseDTO actualizar(Integer id, UsuarioUpdateDTO dto) {
        Usuario u = buscar(id);
        String email = dto.email().trim().toLowerCase();
        if (!email.equals(u.getEmail()) && repo.existsByEmail(email))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un usuario con ese correo");
        u.setNombre(dto.nombre().trim());
        u.setEmail(email);
        u.setRol(dto.rol());
        if (dto.password() != null && !dto.password().isBlank())
            u.setPassword(encoder.encode(dto.password()));
        return toDto(repo.save(u));
    }

    @Transactional
    public void eliminar(Integer id) { repo.delete(buscar(id)); }

    private Usuario buscar(Integer id) {
        return repo.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado con id: " + id));
    }
    private UsuarioResponseDTO toDto(Usuario u) {
        return new UsuarioResponseDTO(u.getId(), u.getNombre(), u.getEmail(), u.getRol());
    }
}