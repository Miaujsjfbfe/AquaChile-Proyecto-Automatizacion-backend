package com.aquachile.psicolaboralApi.Evaluacion;

import com.aquachile.psicolaboralApi.Candidato.Candidato;
import com.aquachile.psicolaboralApi.Dto.*;
import com.aquachile.psicolaboralApi.Enum.*;
import com.aquachile.psicolaboralApi.Solicitud.Solicitud;
import com.aquachile.psicolaboralApi.Solicitud.SolicitudRepository;
import com.aquachile.psicolaboralApi.Usuario.Usuario;
import com.aquachile.psicolaboralApi.Usuario.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.*;
import java.util.*;


@Service
@RequiredArgsConstructor
public class EvaluacionService {

    private final EvaluacionRepository repo;
    private final SolicitudRepository solicitudRepo;
    private final UsuarioRepository usuarioRepo;

    @Transactional
    public EvaluacionResponseDTO crear(EvaluacionRequestDTO dto) {
        Solicitud solicitud = solicitudRepo.findById(dto.solicitudId()).orElseThrow(() ->
                notFound("Solicitud", dto.solicitudId()));
        if (repo.existsBySolicitudId(solicitud.getId()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La solicitud ya tiene una evaluación");
        Usuario evaluador = obtenerEvaluador(dto.evaluadorId());
        if (repo.existsByEvaluadorIdAndFechaEvaluacion(evaluador.getId(), dto.fechaEvaluacion()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El evaluador ya tiene una evaluación a esa hora");

        Evaluacion e = new Evaluacion();
        e.setSolicitud(solicitud);
        e.setEvaluador(evaluador);
        e.setFechaEvaluacion(dto.fechaEvaluacion());
        e.setModalidad(dto.modalidad());
        e.setEstadoEvaluacion(EstadoEvaluacion.PENDIENTE);
        solicitud.setEstado(EstadoSolicitud.EN_PROCESO);

        return toDto(repo.save(e));
        // AQUÍ LANZAR CORREO CON RESEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEND
    }

    @Transactional(readOnly = true)
    public List<EvaluacionResponseDTO> listar(EstadoEvaluacion estado, LocalDate fecha, Integer evaluadorId) {
        Specification<Evaluacion> spec = (r, q, cb) -> cb.conjunction();
        if (estado != null)
            spec = spec.and((r, q, cb) -> cb.equal(r.get("estadoEvaluacion"), estado));
        if (evaluadorId != null)
            spec = spec.and((r, q, cb) -> cb.equal(r.get("evaluador").get("id"), evaluadorId));
        if (fecha != null) {
            LocalDateTime ini = fecha.atStartOfDay();
            LocalDateTime fin = fecha.plusDays(1).atStartOfDay();
            spec = spec.and((r, q, cb) -> cb.and(
                    cb.greaterThanOrEqualTo(r.<LocalDateTime>get("fechaEvaluacion"), ini),
                    cb.lessThan(r.<LocalDateTime>get("fechaEvaluacion"), fin)));
        }
        return repo.findAll(spec, Sort.by("fechaEvaluacion")).stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public EvaluacionResponseDTO obtener(Integer id) { return toDto(buscar(id)); }

    @Transactional
    public EvaluacionResponseDTO actualizar(Integer id, EvaluacionUpdateDTO dto) {
        Evaluacion e = buscar(id);
        Usuario evaluador = obtenerEvaluador(dto.evaluadorId());
        if (repo.existsByEvaluadorIdAndFechaEvaluacionAndIdNot(evaluador.getId(), dto.fechaEvaluacion(), id))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El evaluador ya tiene una evaluación a esa hora");
        if (dto.estado() == EstadoEvaluacion.FINALIZADA
                && (dto.resultadoObservaciones() == null || dto.resultadoObservaciones().isBlank()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Para finalizar la evaluación debes registrar observaciones");

        e.setEvaluador(evaluador);
        e.setFechaEvaluacion(dto.fechaEvaluacion());
        e.setModalidad(dto.modalidad());
        e.setEstadoEvaluacion(dto.estado());
        e.setResultadoObservaciones(dto.resultadoObservaciones());
        sincronizarSolicitud(e);
        return toDto(repo.save(e));
    }

    @Transactional
    public void eliminar(Integer id) {
        Evaluacion e = buscar(id);
        e.getSolicitud().setEstado(EstadoSolicitud.PENDIENTE);
        repo.delete(e);
    }

    @Transactional(readOnly = true)
    public Map<EstadoEvaluacion, Long> resumen() {   // para las tarjetas del dashboard
        Map<EstadoEvaluacion, Long> m = new EnumMap<>(EstadoEvaluacion.class);
        for (EstadoEvaluacion s : EstadoEvaluacion.values()) m.put(s, repo.countByEstadoEvaluacion(s));
        return m;
    }

    private void sincronizarSolicitud(Evaluacion e) {
        e.getSolicitud().setEstado(switch (e.getEstadoEvaluacion()) {
            case FINALIZADA -> EstadoSolicitud.FINALIZADA;
            case CANCELADA -> EstadoSolicitud.PENDIENTE;
            default -> EstadoSolicitud.EN_PROCESO;
        });
    }

    private Usuario obtenerEvaluador(Integer id) {
        Usuario u = usuarioRepo.findById(id).orElseThrow(() -> notFound("Usuario", id));
        if (u.getRol() != Rol.EVALUADOR)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El usuario no tiene rol de evaluador");
        return u;
    }

    private Evaluacion buscar(Integer id) {
        return repo.findById(id).orElseThrow(() -> notFound("Evaluación", id));
    }

    private ResponseStatusException notFound(String entidad, Integer id) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, entidad + " no encontrada con id: " + id);
    }

    private EvaluacionResponseDTO toDto(Evaluacion e) {
        Solicitud s = e.getSolicitud();
        Candidato c = s.getCandidato();
        Usuario u = e.getEvaluador();
        return new EvaluacionResponseDTO(e.getId(), e.getFechaEvaluacion(), e.getModalidad(),
                e.getEstadoEvaluacion(), e.getResultadoObservaciones(), s.getId(), s.getCargo(),
                new CandidatoDTO(c.getId(), c.getNombre(), c.getEmail(), c.getRut(), c.getTelefono()),
                new UsuarioResponseDTO(u.getId(), u.getNombre(), u.getEmail(), u.getRol()));
    }
}