package com.aquachile.psicolaboralApi.Dto;

public record LoginResponseDTO(String token, String tipo, long expiraEnSegundos, UsuarioResponseDTO usuario) {}