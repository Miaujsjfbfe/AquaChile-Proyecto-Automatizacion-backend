package com.aquachile.psicolaboralApi.Candidato;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CandidatoService {

    private final CandidatoRepository candidatoRepository;

    public List<Candidato> listarTodos() {
        return candidatoRepository.findAll();
    }

    public Candidato obtenerPorId(Integer id) {
        return candidatoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Candidato no encontrado con id: " + id
                ));
    }

    public Candidato guardarOActualizarDesdeFormulario(String nombre, String correo, String rut, String telefono) {
        String emailNormalizado = correo.trim().toLowerCase();
        String rutNormalizado = (rut != null && !rut.isBlank()) ? rut.trim().toUpperCase() : null;

        return candidatoRepository.findByEmail(emailNormalizado)
                .map(existente -> {
                    existente.setNombre(nombre.trim());
                    if (rutNormalizado != null) {
                        existente.setRut(rutNormalizado);
                    }
                    if (telefono != null && !telefono.isBlank()) {
                        existente.setTelefono(telefono.trim());
                    }
                    return candidatoRepository.save(existente);
                })
                .orElseGet(() -> {
                    Candidato nuevo = new Candidato();
                    nuevo.setNombre(nombre.trim());
                    nuevo.setEmail(emailNormalizado);
                    nuevo.setRut(rutNormalizado);
                    nuevo.setTelefono(telefono != null && !telefono.isBlank() ? telefono.trim() : null);
                    return candidatoRepository.save(nuevo);
                });
    }
}