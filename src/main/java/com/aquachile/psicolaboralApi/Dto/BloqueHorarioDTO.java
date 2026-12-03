package com.aquachile.psicolaboralApi.Dto;

import java.time.LocalTime;

public record BloqueHorarioDTO(
        LocalTime horaInicio,
        LocalTime horaFin,
        boolean disponible,
        String motivo) {}   // null si está disponible; "OCUPADO" o "PASADO" si no