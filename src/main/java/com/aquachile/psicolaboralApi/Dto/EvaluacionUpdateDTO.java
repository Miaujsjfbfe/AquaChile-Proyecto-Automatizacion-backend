package com.aquachile.psicolaboralApi.Dto;

import com.aquachile.psicolaboralApi.Enum.EstadoEvaluacion;
import com.aquachile.psicolaboralApi.Enum.ModalidadEvaluacion;
import jakarta.validation.constraints.*;

import java.time.LocalDateTime;

public record EvaluacionUpdateDTO(
        @NotNull Integer evaluadorId,
        @NotNull LocalDateTime fechaEvaluacion,
        @NotNull ModalidadEvaluacion modalidad,
        @NotNull EstadoEvaluacion estado,
        String resultadoObservaciones) {}
