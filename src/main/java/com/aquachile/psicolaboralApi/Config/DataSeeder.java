package com.aquachile.psicolaboralApi.Config;

import com.aquachile.psicolaboralApi.Enum.Rol;
import com.aquachile.psicolaboralApi.Usuario.Usuario;
import com.aquachile.psicolaboralApi.Usuario.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UsuarioRepository usuarioRepo;
    private final PasswordEncoder encoder;

    //AGREGANDO DATOS MOCK
    @Override
    public void run(String... args) {
        if (usuarioRepo.count() > 0) return;
        crear("Reclutador Demo", "reclutador@aquachile.cl", Rol.RECLUTADOR);
        crear("Paz Oyarzún", "paz.oyarzun.000@gmail.com", Rol.EVALUADOR);
        //Mi correo para conectarme a calendar de GOOGLE
    }

    private void crear(String nombre, String email, Rol rol) {
        Usuario u = new Usuario();
        u.setNombre(nombre);
        u.setEmail(email);
        u.setPassword(encoder.encode("Demo1234!"));
        u.setRol(rol);
        usuarioRepo.save(u);
    }
}