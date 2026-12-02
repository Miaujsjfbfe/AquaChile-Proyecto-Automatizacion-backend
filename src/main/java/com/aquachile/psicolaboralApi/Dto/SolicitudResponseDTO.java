package com.aquachile.psicolaboralApi.Dto;

import com.aquachile.psicolaboralApi.Enum.EstadoSolicitud;
import java.time.LocalDateTime;

public record SolicitudResponseDTO(
        Integer id,
        LocalDateTime fechaSolicitud,
        EstadoSolicitud estado,
        String cargo,
        String familiaCargo,
        boolean tieneCv,
        CandidatoDTO candidato
) {
}