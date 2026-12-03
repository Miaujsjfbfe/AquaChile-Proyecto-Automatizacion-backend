package com.aquachile.psicolaboralApi.Evaluacion;

import com.aquachile.psicolaboralApi.Enum.EstadoEvaluacion;
import com.aquachile.psicolaboralApi.Enum.ModalidadEvaluacion;
import com.aquachile.psicolaboralApi.Solicitud.Solicitud;
import com.aquachile.psicolaboralApi.Usuario.Usuario;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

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

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_evaluacion", nullable = false, length = 20)
    private EstadoEvaluacion estadoEvaluacion = EstadoEvaluacion.PENDIENTE;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "google_event_id", length = 100)
    private String googleEventId;

    @Column(name = "enlace_meet", length = 255)
    private String enlaceMeet;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ModalidadEvaluacion modalidad;

    @Column(name = "fecha_evaluacion", nullable = false)
    private LocalDate fechaEvaluacion;      // el día

    @Column(name = "hora_inicio", nullable = false)
    private LocalTime horaInicio;

    @Column(name = "hora_fin", nullable = false)
    private LocalTime horaFin;

    @Column(name = "resultado_observaciones", columnDefinition = "TEXT")
    private String resultadoObservaciones;
    //Esto seria al final de la evaluacion. Un veredicto.
}