package com.aquachile.psicolaboralApi.Evaluacion;

import com.aquachile.psicolaboralApi.Dto.BloqueHorarioDTO;
import com.aquachile.psicolaboralApi.Enum.EstadoEvaluacion;
import com.aquachile.psicolaboralApi.Enum.Rol;
import com.aquachile.psicolaboralApi.Google.GoogleCalendarService;
import com.aquachile.psicolaboralApi.Usuario.Usuario;
import com.aquachile.psicolaboralApi.Usuario.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.*;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DisponibilidadService {

    private static final ZoneId ZONA = ZoneId.of("America/Santiago");

    private final EvaluacionRepository repo;
    private final UsuarioRepository usuarioRepo;
    private final GoogleCalendarService google;

    @Transactional(readOnly = true)
    public List<BloqueHorarioDTO> obtener(Integer evaluadorId, LocalDate fecha) {
        Usuario u = usuarioRepo.findById(evaluadorId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado con id: " + evaluadorId));
        if (u.getRol() != Rol.EVALUADOR)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El usuario no tiene rol de evaluador");

        LocalDateTime ahora = LocalDateTime.now(ZONA);
        List<Evaluacion> agendadas = repo.findByEvaluadorIdAndFechaEvaluacionAndEstadoEvaluacionNot(
                evaluadorId, fecha, EstadoEvaluacion.CANCELADA);
        List<GoogleCalendarService.Intervalo> externos =
                google.estaConectado(u) ? google.ocupados(u, fecha) : List.of();

        return BloquesHorario.BLOQUES.stream().map(b -> {
            LocalDateTime ini = LocalDateTime.of(fecha, b.inicio());
            LocalDateTime fin = LocalDateTime.of(fecha, b.fin());
            boolean ocupado = agendadas.stream().anyMatch(ev ->
                    ev.getHoraInicio().isBefore(b.fin()) && ev.getHoraFin().isAfter(b.inicio()))
                    || externos.stream().anyMatch(i -> i.inicio().isBefore(fin) && i.fin().isAfter(ini));
            boolean pasado = ini.isBefore(ahora);
            String motivo = ocupado ? "OCUPADO" : pasado ? "PASADO" : null;
            return new BloqueHorarioDTO(b.inicio(), b.fin(), motivo == null, motivo);
        }).toList();
    }
}