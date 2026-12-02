package com.aquachile.psicolaboralApi.Evaluacion;

import com.aquachile.psicolaboralApi.Enum.EstadoEvaluacion;
import com.aquachile.psicolaboralApi.Enum.ModalidadEvaluacion;
import com.aquachile.psicolaboralApi.Solicitud.Solicitud;
import com.aquachile.psicolaboralApi.Usuario.Usuario;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "evaluaciones")
public class Evaluacion {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "solicitud_id", nullable = false, unique = true)
    private Solicitud solicitud;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "evaluador_id", nullable = false)
    private Usuario evaluador;

    @Column(name = "fecha_evaluacion", nullable = false)
    private LocalDateTime fechaEvaluacion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ModalidadEvaluacion modalidad;

    @Column(name = "resultado_observaciones", columnDefinition = "TEXT")
    private String resultadoObservaciones;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_evaluacion", nullable = false, length = 20)
    private EstadoEvaluacion estadoEvaluacion = EstadoEvaluacion.PENDIENTE;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}