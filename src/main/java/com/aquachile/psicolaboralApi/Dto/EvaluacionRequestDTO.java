package com.aquachile.psicolaboralApi.Dto;

import com.aquachile.psicolaboralApi.Enum.ModalidadEvaluacion;
import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.time.LocalTime;

public record EvaluacionRequestDTO(
        @NotNull Integer solicitudId,
        @NotNull Integer evaluadorId,
        @NotNull LocalDate fechaEvaluacion,
        @NotNull LocalTime horaInicio,
        @NotNull LocalTime horaFin,
        @NotNull ModalidadEvaluacion modalidad) {}