package com.aquachile.psicolaboralApi.Dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SolicitudFormularioDTO {
    @NotBlank
    private String nombrePostulante;
    @NotBlank @Email
    private String correo;
    @NotBlank
    private String rut;
    private String telefono;
    @NotBlank
    private String nombreCargo;
    @NotBlank
    private String familiaCargo;
    private Integer ofertaId;
}


//public class SolicitudFormularioDTO {   // @Data (Lombok)
//    @NotBlank private String nombrePostulante;
//    @NotBlank @Email private String correo;
//    @NotBlank private String rut;
//    private String telefono;
//    @NotNull private Integer ofertaId;
//}