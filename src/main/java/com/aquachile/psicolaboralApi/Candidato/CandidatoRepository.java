package com.aquachile.psicolaboralApi.Candidato;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CandidatoRepository extends JpaRepository<Candidato, Integer> {
    Optional<Candidato> findByEmail(String email);
    Optional<Candidato> findByRut(String rut);
}