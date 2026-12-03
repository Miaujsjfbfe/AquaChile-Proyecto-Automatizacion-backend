package com.aquachile.psicolaboralApi.Google;

import com.aquachile.psicolaboralApi.Candidato.Candidato;
import com.aquachile.psicolaboralApi.Enum.ModalidadEvaluacion;
import com.aquachile.psicolaboralApi.Evaluacion.Evaluacion;
import com.aquachile.psicolaboralApi.Solicitud.Solicitud;
import com.aquachile.psicolaboralApi.Usuario.Usuario;
import com.google.api.client.auth.oauth2.BearerToken;
import com.google.api.client.auth.oauth2.ClientParametersAuthentication;
import com.google.api.client.auth.oauth2.Credential;
import com.google.api.client.auth.oauth2.TokenResponseException;
import com.google.api.client.googleapis.json.GoogleJsonResponseException;
import com.google.api.client.http.HttpTransport;
import com.google.api.client.json.JsonFactory;
import com.google.api.client.util.DateTime;
import com.google.api.services.calendar.Calendar;
import com.google.api.services.calendar.model.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.time.*;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
public class GoogleCalendarService {

    private static final ZoneId ZONA = ZoneId.of("America/Santiago");
    private static final String CALENDARIO = "primary";

    public record Intervalo(LocalDateTime inicio, LocalDateTime fin) {}
    public record EventoCreado(String eventId, String enlaceMeet) {}

    private final HttpTransport transport;
    private final JsonFactory json;
    private final String clientId;
    private final String clientSecret;

    public GoogleCalendarService(HttpTransport transport, JsonFactory json,
                                 @Value("${google.client-id}") String clientId,
                                 @Value("${google.client-secret}") String clientSecret) {
        this.transport = transport;
        this.json = json;
        this.clientId = clientId;
        this.clientSecret = clientSecret;
    }

    public boolean estaConectado(Usuario u) {
        return u.getGoogleRefreshToken() != null && !u.getGoogleRefreshToken().isBlank();
    }

    /** Bloques en que el evaluador tiene algo ocupado en su calendario ese día. */
    public List<Intervalo> ocupados(Usuario evaluador, LocalDate fecha) {
        try {
            FreeBusyRequest req = new FreeBusyRequest()
                    .setTimeMin(dt(fecha.atStartOfDay()))
                    .setTimeMax(dt(fecha.plusDays(1).atStartOfDay()))
                    .setTimeZone(ZONA.getId())
                    .setItems(List.of(new FreeBusyRequestItem().setId(CALENDARIO)));
            FreeBusyResponse resp = cliente(evaluador).freebusy().query(req).execute();
            return resp.getCalendars().values().stream()
                    .filter(c -> c.getBusy() != null)
                    .flatMap(c -> c.getBusy().stream())
                    .map(p -> new Intervalo(aLocal(p.getStart()), aLocal(p.getEnd())))
                    .toList();
        } catch (IOException ex) {
            throw traducir(ex, "consultar la disponibilidad");
        }
    }

    public EventoCreado crearEvento(Usuario evaluador, Evaluacion e, boolean conMeet) {
        try {
            Calendar cal = cliente(evaluador);
            Event evento = construirEvento(e);
            if (conMeet) {
                evento.setConferenceData(new ConferenceData().setCreateRequest(
                        new CreateConferenceRequest()
                                .setRequestId(UUID.randomUUID().toString())
                                .setConferenceSolutionKey(new ConferenceSolutionKey().setType("hangoutsMeet"))));
            }
            Event creado = cal.events().insert(CALENDARIO, evento).setConferenceDataVersion(1).execute();
            String link = creado.getHangoutLink();
            if (conMeet && link == null)   // a veces la sala tarda un instante en quedar lista
                link = cal.events().get(CALENDARIO, creado.getId()).execute().getHangoutLink();
            return new EventoCreado(creado.getId(), link);
        } catch (IOException ex) {
            throw traducir(ex, "crear el evento");
        }
    }

    public void actualizarHorario(Usuario evaluador, String eventId, Evaluacion e) {
        try {
            Event cambios = new Event()
                    .setStart(fechaHora(e.getFechaEvaluacion(), e.getHoraInicio()))
                    .setEnd(fechaHora(e.getFechaEvaluacion(), e.getHoraFin()));
            cliente(evaluador).events().patch(CALENDARIO, eventId, cambios).execute();
        } catch (IOException ex) {
            throw traducir(ex, "actualizar el evento");
        }
    }

    /** Best-effort: si falla, no debe impedir cancelar o eliminar la evaluación. */
    public void eliminarEvento(Usuario evaluador, String eventId) {
        try {
            cliente(evaluador).events().delete(CALENDARIO, eventId).execute();
        } catch (GoogleJsonResponseException ex) {
            if (ex.getStatusCode() != 404 && ex.getStatusCode() != 410)
                log.warn("No se pudo eliminar el evento {}: {}", eventId, ex.getMessage());
        } catch (IOException | ResponseStatusException ex) {
            log.warn("No se pudo eliminar el evento {}: {}", eventId, ex.getMessage());
        }
    }

    // ---------- helpers ----------

    private Calendar cliente(Usuario evaluador) {
        if (!estaConectado(evaluador))
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "El evaluador no ha conectado su cuenta de Google");
        Credential cred = new Credential.Builder(BearerToken.authorizationHeaderAccessMethod())
                .setTransport(transport)
                .setJsonFactory(json)
                .setTokenServerEncodedUrl("https://oauth2.googleapis.com/token")
                .setClientAuthentication(new ClientParametersAuthentication(clientId, clientSecret))
                .build()
                .setRefreshToken(evaluador.getGoogleRefreshToken());
        return new Calendar.Builder(transport, json, cred).setApplicationName("AquaChile Psicolaboral").build();
    }

    private Event construirEvento(Evaluacion e) {
        Solicitud s = e.getSolicitud();
        Candidato c = s.getCandidato();
        String descripcion = "Cargo: " + s.getCargo()
                + "\nCandidato: " + c.getNombre()
                + "\nCorreo: " + c.getEmail()
                + (c.getTelefono() != null ? "\nTeléfono: " + c.getTelefono() : "")
                + "\nModalidad: " + e.getModalidad();
        Event ev = new Event()
                .setSummary("Evaluación psicolaboral - " + c.getNombre())
                .setDescription(descripcion)
                .setStart(fechaHora(e.getFechaEvaluacion(), e.getHoraInicio()))
                .setEnd(fechaHora(e.getFechaEvaluacion(), e.getHoraFin()));
        if (e.getModalidad() != ModalidadEvaluacion.ONLINE)
            ev.setLocation("Oficinas centrales Puerto Montt / Sala de evaluación");
        return ev;
    }

    private EventDateTime fechaHora(LocalDate fecha, LocalTime hora) {
        return new EventDateTime().setDateTime(dt(LocalDateTime.of(fecha, hora))).setTimeZone(ZONA.getId());
    }

    private DateTime dt(LocalDateTime ldt) {
        return new DateTime(ldt.atZone(ZONA).toInstant().toEpochMilli());
    }

    private LocalDateTime aLocal(DateTime d) {
        return Instant.ofEpochMilli(d.getValue()).atZone(ZONA).toLocalDateTime();
    }

    private ResponseStatusException traducir(IOException ex, String accion) {
        if (ex instanceof TokenResponseException)
            return new ResponseStatusException(HttpStatus.CONFLICT,
                    "La conexión con Google del evaluador expiró o fue revocada; debe volver a conectar su cuenta");
        log.error("Error de Google Calendar al {}", accion, ex);
        return new ResponseStatusException(HttpStatus.BAD_GATEWAY, "No se pudo " + accion + " en Google Calendar");
    }
}