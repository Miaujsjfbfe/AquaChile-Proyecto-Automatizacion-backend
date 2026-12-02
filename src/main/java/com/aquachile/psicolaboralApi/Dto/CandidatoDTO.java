package com.aquachile.psicolaboralApi.Dto;

public record CandidatoDTO(
        Integer id,
        String nombre,
        String email,
        String rut,
        String telefono
) {
}