package com.aquachile.psicolaboralApi.OfertaLaboral;

import com.aquachile.psicolaboralApi.Enum.Modalidad;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "ofertas_laborales")
public class OfertaLaboral {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 150)
    private String cargo;

    @Column(nullable = false, length = 100)
    private String categoria; // familia de cargo

    @Column(nullable = false, length = 150)
    private String ubicacion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Modalidad modalidad;

    @CreationTimestamp
    @Column(name = "fecha_publicacion")
    private LocalDate fechaPublicacion;

    @Column(nullable = false)
    private Integer cupos;

    @Column(nullable = false, columnDefinition = "TEXT") private String descripcion;
    @Column(columnDefinition = "TEXT")
    private String funciones;

    @Column(columnDefinition = "TEXT")
    private String requisitos;

    @Column(columnDefinition = "TEXT")
    private String beneficios;

    @Column(name = "sueldo_min")
    private Integer sueldoMin;

    @Column(name = "sueldo_max")
    private Integer sueldoMax;

    @Column(nullable = false)
    private boolean publicada = false;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}