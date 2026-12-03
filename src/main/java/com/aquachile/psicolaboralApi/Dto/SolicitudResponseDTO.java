package com.aquachile.psicolaboralApi.Dto;

import com.aquachile.psicolaboralApi.Enum.EstadoSolicitud;
import java.time.LocalDateTime;
import java.util.List;

public record SolicitudResponseDTO(
        Integer id,
        LocalDateTime fechaSolicitud,
        EstadoSolicitud estado,
        String cargo,
        String familiaCargo,
        boolean tieneCv,
        CandidatoDTO candidato,
        String resumenCv,
        List<String> puntosClave,
        List<String> etiquetas,
        Integer afinidad,
        List<String> coincidencias,
        List<String> brechas,
        String analisisIaEstado
) {}