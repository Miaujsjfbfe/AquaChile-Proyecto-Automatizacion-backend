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
        @PositiveOrZero Integer sueldoMin,
        @PositiveOrZero Integer sueldoMax,
        @NotBlank @Size(min = 20) String descripcion,
        @NotBlank @Size(min = 20) String funciones,
        @NotBlank @Size(min = 20) String requisitos,
        String beneficios

) {}

