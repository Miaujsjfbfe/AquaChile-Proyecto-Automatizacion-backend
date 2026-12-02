package com.aquachile.psicolaboralApi.Dto;

import com.aquachile.psicolaboralApi.Enum.Modalidad;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.*;
import jakarta.validation.constraints.Size;

public record OfertaRequestDTO(
        @NotBlank @Size(max = 150)
        String cargo,
        @NotBlank String categoria,
        @NotBlank String ubicacion,
        @NotNull Modalidad modalidad,
        @NotNull @Min(1) Integer cupos,
        @NotBlank String descripcion,
        String funciones, String requisitos, String beneficios,
        @PositiveOrZero Integer sueldoMin,
        @PositiveOrZero Integer sueldoMax) {}

