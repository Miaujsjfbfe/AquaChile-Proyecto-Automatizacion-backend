package com.aquachile.psicolaboralApi.Solicitud;

import com.aquachile.psicolaboralApi.Candidato.Candidato;
import com.aquachile.psicolaboralApi.Config.ListaTextoConverter;
import com.aquachile.psicolaboralApi.Enum.EstadoSolicitud;
import com.aquachile.psicolaboralApi.OfertaLaboral.OfertaLaboral;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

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

    //LO DE LA IA
    @Column(name = "resumen_cv", columnDefinition = "TEXT")
    private String resumenCv;

    @Convert(converter = ListaTextoConverter.class)
    @Column(name = "puntos_clave", columnDefinition = "TEXT")
    private List<String> puntosClave = new ArrayList<>();

    @Convert(converter = ListaTextoConverter.class)
    @Column(columnDefinition = "TEXT")
    private List<String> etiquetas = new ArrayList<>();

    private Integer afinidad;   // 0 a 100

    @Convert(converter = ListaTextoConverter.class)
    @Column(columnDefinition = "TEXT")
    private List<String> coincidencias = new ArrayList<>();

    @Convert(converter = ListaTextoConverter.class)
    @Column(columnDefinition = "TEXT")
    private List<String> brechas = new ArrayList<>();

    @Column(name = "analisis_ia_estado", length = 20)
    private String analisisIaEstado;   // COMPLETADO | ERROR | OMITIDO
}