package com.aquachile.psicolaboralApi.Dto;

import com.aquachile.psicolaboralApi.Enum.Modalidad;

import java.time.LocalDate;

public record OfertaResponseDTO(
        Integer id, String cargo, String categoria, String ubicacion, Modalidad modalidad,
        LocalDate fechaPublicacion, Integer cupos, String descripcion, String funciones,
        String requisitos, String beneficios, Integer sueldoMin, Integer sueldoMax,
        boolean publicada) {}
