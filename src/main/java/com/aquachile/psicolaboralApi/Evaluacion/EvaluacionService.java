package com.aquachile.psicolaboralApi.Evaluacion;

import com.aquachile.psicolaboralApi.Candidato.Candidato;
import com.aquachile.psicolaboralApi.Dto.*;
import com.aquachile.psicolaboralApi.Enum.*;
import com.aquachile.psicolaboralApi.Google.GoogleCalendarService;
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

    private static final ZoneId ZONA = ZoneId.of("America/Santiago");

    private final EvaluacionRepository repo;
    private final SolicitudRepository solicitudRepo;
    private final UsuarioRepository usuarioRepo;

    private final GoogleCalendarService google;

    @Transactional
    public EvaluacionResponseDTO crear(EvaluacionRequestDTO dto) {
        Solicitud solicitud = solicitudRepo.findById(dto.solicitudId()).orElseThrow(() ->
                notFound("Solicitud", dto.solicitudId()));
        if (repo.existsBySolicitudId(solicitud.getId()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La solicitud ya tiene una evaluación");
        Usuario evaluador = obtenerEvaluador(dto.evaluadorId());

        validarHorario(dto.fechaEvaluacion(), dto.horaInicio(), dto.horaFin());
        validarFuturo(dto.fechaEvaluacion(), dto.horaInicio());
        if (repo.existeSolape(evaluador.getId(), dto.fechaEvaluacion(), dto.horaInicio(), dto.horaFin(), -1))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El evaluador ya tiene una evaluación en ese horario");
        validarCalendarioLibre(evaluador, dto.fechaEvaluacion(), dto.horaInicio(), dto.horaFin());
        if (dto.modalidad() == ModalidadEvaluacion.ONLINE && !google.estaConectado(evaluador))
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "El evaluador debe conectar su cuenta de Google para agendar una evaluación online");

        Evaluacion e = new Evaluacion();
        e.setSolicitud(solicitud);
        e.setEvaluador(evaluador);
        e.setFechaEvaluacion(dto.fechaEvaluacion());
        e.setHoraInicio(dto.horaInicio());
        e.setHoraFin(dto.horaFin());
        e.setModalidad(dto.modalidad());
        e.setEstadoEvaluacion(EstadoEvaluacion.PENDIENTE);
        solicitud.setEstado(EstadoSolicitud.EN_PROCESO);

        crearEnCalendario(e);   // si falla, se revierte todo y no queda la evaluación guardada
        return toDto(repo.save(e));
        // AQUÍ después: enviar el correo con Resend (el enlace ya viene en e.getEnlaceMeet())
    }

    @Transactional
    public EvaluacionResponseDTO actualizar(Integer id, EvaluacionUpdateDTO dto) {
        Evaluacion e = buscar(id);
        Usuario anterior = e.getEvaluador();
        EstadoEvaluacion estadoPrevio = e.getEstadoEvaluacion();
        Usuario evaluador = obtenerEvaluador(dto.evaluadorId());

        validarHorario(dto.fechaEvaluacion(), dto.horaInicio(), dto.horaFin());

        boolean activa = dto.estado() != EstadoEvaluacion.CANCELADA
                && dto.estado() != EstadoEvaluacion.FINALIZADA;
        boolean cambioHorario = !e.getFechaEvaluacion().equals(dto.fechaEvaluacion())
                || !e.getHoraInicio().equals(dto.horaInicio())
                || !e.getHoraFin().equals(dto.horaFin());
        boolean cambioEvaluador = !anterior.getId().equals(evaluador.getId());
        boolean cambioModalidad = e.getModalidad() != dto.modalidad();
        boolean reactivada = estadoPrevio == EstadoEvaluacion.CANCELADA && activa;
        boolean cambioAgenda = cambioHorario || cambioEvaluador || reactivada;
        boolean hayCambios = cambioAgenda || cambioModalidad;

        if (activa && cambioHorario)
            validarFuturo(dto.fechaEvaluacion(), dto.horaInicio());
        if (dto.estado() != EstadoEvaluacion.CANCELADA
                && repo.existeSolape(evaluador.getId(), dto.fechaEvaluacion(),
                dto.horaInicio(), dto.horaFin(), id))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El evaluador ya tiene una evaluación en ese horario");
        if (activa && cambioAgenda)
            validarCalendarioLibre(evaluador, dto.fechaEvaluacion(), dto.horaInicio(), dto.horaFin());
        if (activa && hayCambios && dto.modalidad() == ModalidadEvaluacion.ONLINE
                && !google.estaConectado(evaluador))
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "El evaluador debe conectar su cuenta de Google para una evaluación online");
        if (dto.estado() == EstadoEvaluacion.FINALIZADA
                && (dto.resultadoObservaciones() == null || dto.resultadoObservaciones().isBlank()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Para finalizar la evaluación debes registrar observaciones");

        e.setEvaluador(evaluador);
        e.setFechaEvaluacion(dto.fechaEvaluacion());
        e.setHoraInicio(dto.horaInicio());
        e.setHoraFin(dto.horaFin());
        e.setModalidad(dto.modalidad());
        e.setEstadoEvaluacion(dto.estado());
        e.setResultadoObservaciones(dto.resultadoObservaciones());
        sincronizarSolicitud(e);
        sincronizarCalendario(e, anterior, activa, hayCambios, cambioEvaluador || cambioModalidad);
        return toDto(repo.save(e));
    }

    @Transactional
    public void eliminar(Integer id) {
        Evaluacion e = buscar(id);
        if (e.getGoogleEventId() != null)
            google.eliminarEvento(e.getEvaluador(), e.getGoogleEventId());
        e.getSolicitud().setEstado(EstadoSolicitud.PENDIENTE);
        repo.delete(e);
    }


    @Transactional(readOnly = true)
    public List<EvaluacionResponseDTO> listar(EstadoEvaluacion estado, LocalDate fecha, Integer evaluadorId) {
        Specification<Evaluacion> spec = (r, q, cb) -> cb.conjunction();
        if (estado != null)
            spec = spec.and((r, q, cb) -> cb.equal(r.get("estadoEvaluacion"), estado));
        if (evaluadorId != null)
            spec = spec.and((r, q, cb) -> cb.equal(r.get("evaluador").get("id"), evaluadorId));
        if (fecha != null)
            spec = spec.and((r, q, cb) -> cb.equal(r.get("fechaEvaluacion"), fecha));
        return repo.findAll(spec, Sort.by("fechaEvaluacion", "horaInicio"))
                .stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public EvaluacionResponseDTO obtener(Integer id) { return toDto(buscar(id)); }


    @Transactional(readOnly = true)
    public Map<EstadoEvaluacion, Long> resumen() {   // para las tarjetas del dashboard
        Map<EstadoEvaluacion, Long> m = new EnumMap<>(EstadoEvaluacion.class);
        for (EstadoEvaluacion s : EstadoEvaluacion.values()) m.put(s, repo.countByEstadoEvaluacion(s));
        return m;
    }

    // ---------- validaciones ----------

    private void validarHorario(LocalDate fecha, LocalTime inicio, LocalTime fin) {
        if (!BloquesHorario.contiene(inicio, fin))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El horario no corresponde a un bloque válido");

        if (!fin.isAfter(inicio))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La hora de fin debe ser posterior a la de inicio");
    }

    private void validarFuturo(LocalDate fecha, LocalTime inicio) {
        if (LocalDateTime.of(fecha, inicio).isBefore(LocalDateTime.now(ZONA)))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La evaluación debe agendarse en una fecha y hora futura");
    }

    // ---------- helpers ----------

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
        return new EvaluacionResponseDTO(e.getId(), e.getFechaEvaluacion(), e.getHoraInicio(), e.getHoraFin(),
                e.getModalidad(), e.getEnlaceMeet(), e.getEstadoEvaluacion(),
                e.getResultadoObservaciones(), s.getId(), s.getCargo(),
                new CandidatoDTO(c.getId(), c.getNombre(), c.getEmail(), c.getRut(), c.getTelefono()),
                new UsuarioResponseDTO(u.getId(), u.getNombre(), u.getEmail(), u.getRol()),
                s.getResumenCv(), s.getPuntosClave(), s.getEtiquetas(),
                s.getAfinidad(), s.getCoincidencias(), s.getBrechas());
    }

    // ---------- calendario ----------

    private void validarCalendarioLibre(Usuario ev, LocalDate fecha, LocalTime ini, LocalTime fin) {
        if (!google.estaConectado(ev)) return;
        LocalDateTime a = LocalDateTime.of(fecha, ini);
        LocalDateTime b = LocalDateTime.of(fecha, fin);
        if (google.ocupados(ev, fecha).stream().anyMatch(i -> i.inicio().isBefore(b) && i.fin().isAfter(a)))
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "El evaluador tiene un compromiso en su Google Calendar en ese horario");
    }

    private void crearEnCalendario(Evaluacion e) {
        Usuario ev = e.getEvaluador();
        if (!google.estaConectado(ev)) return;
        var creado = google.crearEvento(ev, e, e.getModalidad() == ModalidadEvaluacion.ONLINE);
        e.setGoogleEventId(creado.eventId());
        e.setEnlaceMeet(creado.enlaceMeet());
    }

    private void sincronizarCalendario(Evaluacion e, Usuario anterior, boolean activa,
                                       boolean hayCambios, boolean recrear) {
        String eventId = e.getGoogleEventId();
        if (!activa) {   // cancelada: se quita el evento; finalizada: se deja como está
            if (e.getEstadoEvaluacion() == EstadoEvaluacion.CANCELADA && eventId != null) {
                google.eliminarEvento(anterior, eventId);
                e.setGoogleEventId(null);
                e.setEnlaceMeet(null);
            }
            return;
        }
        if (!hayCambios) return;
        if (eventId == null) {
            crearEnCalendario(e);
        } else if (recrear) {   // cambió el evaluador o la modalidad: se rehace el evento (y el Meet)
            google.eliminarEvento(anterior, eventId);
            e.setGoogleEventId(null);
            e.setEnlaceMeet(null);
            crearEnCalendario(e);
        } else {                // solo cambió fecha u hora
            google.actualizarHorario(e.getEvaluador(), eventId, e);
        }
    }

}