package com.aquachile.psicolaboralApi.Dto;

import com.aquachile.psicolaboralApi.Enum.ModalidadEvaluacion;
import jakarta.validation.constraints.*;

import java.time.LocalDateTime;

public record EvaluacionRequestDTO(
        @NotNull Integer solicitudId,
        @NotNull Integer evaluadorId,
        @NotNull @Future LocalDateTime fechaEvaluacion,
        @NotNull ModalidadEvaluacion modalidad) {}