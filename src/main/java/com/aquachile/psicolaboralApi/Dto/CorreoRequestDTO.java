package com.aquachile.psicolaboralApi.Dto;

import lombok.Data;

@Data
public class CorreoRequestDTO {
    private String destinatario;
    private String asunto;
    private String html;
}