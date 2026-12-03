package com.aquachile.psicolaboralApi.IA;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record AnalisisCv(String resumen, List<String> puntosClave, List<String> etiquetas,
                         Integer afinidad, List<String> coincidencias, List<String> brechas) {

    /** Normaliza lo que devuelve el modelo: recorta, quita saltos de línea y limita cantidades. */
    public AnalisisCv limpio() {
        Integer afin = afinidad == null ? null : Math.max(0, Math.min(100, afinidad));
        return new AnalisisCv(
                recortar(resumen, 800),
                limpiar(puntosClave, 6, 300),
                limpiar(etiquetas, 8, 40),
                afin,
                limpiar(coincidencias, 5, 250),
                limpiar(brechas, 5, 250));
    }

    private static String recortar(String s, int max) {
        if (s == null) return "";
        String t = s.replaceAll("\\s+", " ").trim();
        return t.length() > max ? t.substring(0, max) : t;
    }

    private static List<String> limpiar(List<String> items, int maxItems, int maxLargo) {
        if (items == null) return List.of();
        return items.stream()
                .filter(i -> i != null && !i.isBlank())
                .map(i -> recortar(i, maxLargo))
                .distinct()
                .limit(maxItems)
                .toList();
    }
}