package com.aquachile.psicolaboralApi.Solicitud;

import com.aquachile.psicolaboralApi.Candidato.CandidatoService;
import com.aquachile.psicolaboralApi.Dto.CandidatoDTO;
import com.aquachile.psicolaboralApi.Dto.CvGuardado;
import com.aquachile.psicolaboralApi.Dto.SolicitudFormularioDTO;
import com.aquachile.psicolaboralApi.Dto.SolicitudResponseDTO;
import com.aquachile.psicolaboralApi.Enum.EstadoSolicitud;
import com.aquachile.psicolaboralApi.Candidato.Candidato;
import com.aquachile.psicolaboralApi.OfertaLaboral.OfertaLaboral;
import com.aquachile.psicolaboralApi.CV.CvStorageService;
import com.aquachile.psicolaboralApi.OfertaLaboral.OfertaRepository;
import com.aquachile.psicolaboralApi.IA.AnalisisCv;
import com.aquachile.psicolaboralApi.IA.GeminiClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class SolicitudService {

    private static final long MAX_CV_BYTES = 5 * 1024 * 1024;

    private final SolicitudRepository solicitudRepository;
    private final OfertaRepository ofertaRepository;
    private final CandidatoService candidatoService;
    private final CvStorageService cvStorage;
    private final GeminiClient gemini;

    @Transactional
    public SolicitudResponseDTO crear(SolicitudFormularioDTO dto, MultipartFile cv) {
        validarCv(cv);

        OfertaLaboral oferta = ofertaRepository.findById(dto.getOfertaId())
                .filter(OfertaLaboral::isPublicada)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "La oferta no existe o no está publicada"));

        Candidato candidato = candidatoService.guardarOActualizarDesdeFormulario(
                dto.getNombrePostulante(), dto.getCorreo(), dto.getRut(), dto.getTelefono());

        if (solicitudRepository.existsByCandidatoIdAndOfertaId(candidato.getId(), oferta.getId()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya postulaste a esta oferta");

        CvGuardado g = cvStorage.guardar(cv, candidato.getNombre());

        Solicitud s = new Solicitud();
        s.setCandidato(candidato);
        s.setOferta(oferta);
        s.setCargo(oferta.getCargo());
        s.setFamiliaCargo(oferta.getCategoria());
        s.setEstado(EstadoSolicitud.PENDIENTE);
        s.setCarpetaId(g.carpetaId());
        s.setCvPath(g.archivoId());

        analizarCv(s, cv, oferta);

        return toDto(solicitudRepository.save(s));
    }

    @Transactional(readOnly = true)
    public List<SolicitudResponseDTO> listar(EstadoSolicitud estado, String cargo) {
        Specification<Solicitud> spec = (r, q, cb) -> cb.conjunction();
        if (estado != null)
            spec = spec.and((r, q, cb) -> cb.equal(r.get("estado"), estado));
        if (cargo != null && !cargo.isBlank())
            spec = spec.and((r, q, cb) ->
                    cb.like(cb.lower(r.get("cargo")), "%" + cargo.trim().toLowerCase() + "%"));
        return solicitudRepository.findAll(spec, Sort.by(Sort.Direction.DESC, "fechaSolicitud"))
                .stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public SolicitudResponseDTO obtener(Integer id) { return toDto(buscar(id)); }

    @Transactional
    public SolicitudResponseDTO cambiarEstado(Integer id, EstadoSolicitud estado) {
        Solicitud s = buscar(id);
        s.setEstado(estado);
        return toDto(solicitudRepository.save(s));
    }

    @Transactional
    public void eliminar(Integer id) { solicitudRepository.delete(buscar(id)); }

    @Transactional(readOnly = true)
    public byte[] descargarCv(Integer id) {
        Solicitud s = buscar(id);
        if (s.getCvPath() == null)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "La solicitud no tiene CV");
        return cvStorage.leer(s.getCvPath());
    }

    // ---------- IA ----------

    /** Si la IA falla, la postulación se guarda igual con el análisis marcado como ERROR. */
    private void analizarCv(Solicitud s, MultipartFile cv, OfertaLaboral oferta) {
        try {
            AnalisisCv a = gemini.analizarCv(cv.getBytes(), describirOferta(oferta));
            s.setResumenCv(a.resumen());
            s.setPuntosClave(a.puntosClave());
            s.setEtiquetas(a.etiquetas());
            s.setAfinidad(a.afinidad());
            s.setCoincidencias(a.coincidencias());
            s.setBrechas(a.brechas());
            s.setAnalisisIaEstado("COMPLETADO");
        } catch (Exception ex) {
            //log.warn("No se pudo analizar el CV con IA: {}", ex.getMessage());
            log.warn("No se pudo analizar el CV con IA", ex);
            s.setAnalisisIaEstado("ERROR");
        }
    }

    private String describirOferta(OfertaLaboral o) {
        StringBuilder sb = new StringBuilder("Cargo: " + o.getCargo()
                + "\nDescripción: " + o.getDescripcion());
        if (o.getFunciones() != null && !o.getFunciones().isBlank())
            sb.append("\nFunciones: ").append(o.getFunciones());
        if (o.getRequisitos() != null && !o.getRequisitos().isBlank())
            sb.append("\nRequisitos: ").append(o.getRequisitos());
        return sb.toString();
    }

    // ---------- helpers ----------

    private void validarCv(MultipartFile cv) {
        if (cv == null || cv.isEmpty())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El CV es obligatorio");
        if (!"application/pdf".equals(cv.getContentType()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El CV debe ser un PDF");
        if (cv.getSize() > MAX_CV_BYTES)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El CV no puede superar los 5 MB");
    }

    private Solicitud buscar(Integer id) {
        return solicitudRepository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Solicitud no encontrada con id: " + id));
    }

    private SolicitudResponseDTO toDto(Solicitud s) {
        Candidato c = s.getCandidato();
        return new SolicitudResponseDTO(s.getId(), s.getFechaSolicitud(), s.getEstado(),
                s.getCargo(), s.getFamiliaCargo(), s.getCvPath() != null,
                new CandidatoDTO(c.getId(), c.getNombre(), c.getEmail(), c.getRut(), c.getTelefono()),
                s.getResumenCv(), s.getPuntosClave(), s.getEtiquetas(),
                s.getAfinidad(), s.getCoincidencias(), s.getBrechas(), s.getAnalisisIaEstado());
    }
}