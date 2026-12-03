package com.aquachile.psicolaboralApi.Candidato;

import jakarta.transaction.Transactional;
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

    @Transactional
    public Candidato guardarOActualizarDesdeFormulario(String nombre, String correo, String rut, String telefono) {
        Candidato c = candidatoRepository.findByRut(rut)
                .or(() -> candidatoRepository.findByEmail(correo))
                .orElseGet(Candidato::new);
        c.setNombre(nombre);
        c.setEmail(correo);
        c.setRut(rut);
        c.setTelefono(telefono);
        return candidatoRepository.save(c);
    }}