package com.aquachile.psicolaboralApi.Auth;

import com.aquachile.psicolaboralApi.Dto.LoginRequestDTO;
import com.aquachile.psicolaboralApi.Dto.LoginResponseDTO;
import com.aquachile.psicolaboralApi.Dto.UsuarioResponseDTO;
import com.aquachile.psicolaboralApi.Usuario.Usuario;
import com.aquachile.psicolaboralApi.Usuario.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarioRepo;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public LoginResponseDTO login(LoginRequestDTO dto) {
        Usuario u = usuarioRepo.findByEmailIgnoreCase(dto.email()).orElse(null);
        if (u == null || !encoder.matches(dto.password(), u.getPassword()))
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Correo o contraseña incorrectos");
        return new LoginResponseDTO(jwt.generar(u), "Bearer", jwt.segundosDeVigencia(),
                new UsuarioResponseDTO(u.getId(), u.getNombre(), u.getEmail(), u.getRol()));
    }
}