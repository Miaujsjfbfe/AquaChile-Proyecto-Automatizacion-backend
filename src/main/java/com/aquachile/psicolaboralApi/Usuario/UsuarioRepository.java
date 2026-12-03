package com.aquachile.psicolaboralApi.Usuario;

import com.aquachile.psicolaboralApi.Enum.Rol;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {
    Optional<Usuario> findByEmail(String email);   // lo usaremos en el login JWT
    boolean existsByEmail(String email);
    List<Usuario> findByRol(Rol rol);

    Optional<Usuario> findByEmailIgnoreCase(String email);

}