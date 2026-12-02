package com.aquachile.psicolaboralApi.Dto;

import com.aquachile.psicolaboralApi.Enum.EstadoEvaluacion;
import com.aquachile.psicolaboralApi.Enum.ModalidadEvaluacion;

import java.time.LocalDateTime;
public record EvaluacionResponseDTO(
        Integer id, LocalDateTime fechaEvaluacion, ModalidadEvaluacion modalidad,
        EstadoEvaluacion estado, String resultadoObservaciones,
        Integer solicitudId, String cargo, CandidatoDTO candidato,
        UsuarioResponseDTO evaluador) {}