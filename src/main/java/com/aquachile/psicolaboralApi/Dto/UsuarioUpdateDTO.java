package com.aquachile.psicolaboralApi.Dto;
import com.aquachile.psicolaboralApi.Enum.Rol;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;


public record UsuarioUpdateDTO(
        @NotBlank String nombre, @NotBlank @Email String email,
        @Size(min = 8) String password,   // opcional: solo si se quiere cambiar
        @NotNull Rol rol) {}

