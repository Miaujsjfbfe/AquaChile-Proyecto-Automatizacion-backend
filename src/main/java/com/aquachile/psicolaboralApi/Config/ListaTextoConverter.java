package com.aquachile.psicolaboralApi.Config;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Converter
public class ListaTextoConverter implements AttributeConverter<List<String>, String> {

    private static final String SEPARADOR = "\n";

    @Override
    public String convertToDatabaseColumn(List<String> lista) {
        return (lista == null || lista.isEmpty()) ? null : String.join(SEPARADOR, lista);
    }

    @Override
    public List<String> convertToEntityAttribute(String valor) {
        return (valor == null || valor.isBlank())
                ? new ArrayList<>()
                : new ArrayList<>(Arrays.asList(valor.split(SEPARADOR)));
    }
}