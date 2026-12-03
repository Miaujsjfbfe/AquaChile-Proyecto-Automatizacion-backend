package com.aquachile.psicolaboralApi.Evaluacion;

import java.time.LocalTime;
import java.util.List;

public final class BloquesHorario {

    public record Bloque(LocalTime inicio, LocalTime fin) {}

    public static final List<Bloque> BLOQUES = List.of(
            new Bloque(LocalTime.of(9, 0),   LocalTime.of(10, 0)),
            new Bloque(LocalTime.of(10, 30), LocalTime.of(11, 30)),
            new Bloque(LocalTime.of(12, 0),  LocalTime.of(13, 0)),
            new Bloque(LocalTime.of(14, 30), LocalTime.of(15, 30)),
            new Bloque(LocalTime.of(16, 0),  LocalTime.of(17, 0)),
            new Bloque(LocalTime.of(17, 15), LocalTime.of(18, 15)));

    public static boolean contiene(LocalTime inicio, LocalTime fin) {
        return BLOQUES.stream().anyMatch(b -> b.inicio().equals(inicio) && b.fin().equals(fin));
    }

    private BloquesHorario() {}
}