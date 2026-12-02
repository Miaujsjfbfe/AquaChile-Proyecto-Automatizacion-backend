package com.aquachile.psicolaboralApi.Solicitud;

import com.aquachile.psicolaboralApi.Candidato.Candidato;
import com.aquachile.psicolaboralApi.Enum.EstadoSolicitud;
import com.aquachile.psicolaboralApi.OfertaLaboral.OfertaLaboral;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "solicitudes")
public class Solicitud {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "candidato_id")
    private Candidato candidato;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "oferta_id")
    private OfertaLaboral oferta;

    @Column(nullable = false, length = 100) private String cargo;
    @Column(name = "familia_cargo", nullable = false, length = 100)
    private String familiaCargo;

    @Column(name = "cv_path")
    private String cvPath;

    //NUEVO
    @Column(name = "carpeta_id") private String carpetaId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoSolicitud estado = EstadoSolicitud.PENDIENTE;

    @CreationTimestamp
    @Column(name = "fecha_solicitud", updatable = false)
    private LocalDateTime fechaSolicitud;
}