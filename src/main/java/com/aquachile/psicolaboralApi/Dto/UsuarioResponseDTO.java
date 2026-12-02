package com.aquachile.psicolaboralApi.Dto;

import com.aquachile.psicolaboralApi.Enum.Rol;

public record UsuarioResponseDTO(
        Integer id,
        String nombre,
        String email,
        Rol rol) {}