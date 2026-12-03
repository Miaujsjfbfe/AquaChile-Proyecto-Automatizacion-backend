package com.aquachile.psicolaboralApi.Dto;

import com.aquachile.psicolaboralApi.Enum.EstadoEvaluacion;
import com.aquachile.psicolaboralApi.Enum.ModalidadEvaluacion;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

public record EvaluacionResponseDTO(
        Integer id, LocalDate fechaEvaluacion, LocalTime horaInicio, LocalTime horaFin,
        ModalidadEvaluacion modalidad, String enlaceMeet,
        EstadoEvaluacion estado, String resultadoObservaciones,
        Integer solicitudId, String cargo, CandidatoDTO candidato, UsuarioResponseDTO evaluador,
        String resumenCv, List<String> puntosClave, List<String> etiquetas,
        Integer afinidad, List<String> coincidencias, List<String> brechas) {}