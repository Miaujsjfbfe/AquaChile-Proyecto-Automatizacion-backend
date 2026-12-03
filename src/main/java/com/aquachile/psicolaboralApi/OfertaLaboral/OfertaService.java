package com.aquachile.psicolaboralApi.OfertaLaboral;

import com.aquachile.psicolaboralApi.Dto.OfertaRequestDTO;
import com.aquachile.psicolaboralApi.Dto.OfertaResponseDTO;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OfertaService {

    private final OfertaRepository repo;

    @Transactional(readOnly = true)
    public List<OfertaResponseDTO> listarPublicas(String q, String categoria) {
        Specification<OfertaLaboral> spec = (r, cq, cb) -> cb.isTrue(r.get("publicada"));
        if (q != null && !q.isBlank())
            spec = spec.and((r, cq, cb) ->
                    cb.like(cb.lower(r.get("cargo")), "%" + q.trim().toLowerCase() + "%"));
        if (categoria != null && !categoria.isBlank())
            spec = spec.and((r, cq, cb) -> cb.equal(r.get("categoria"), categoria));
        return repo.findAll(spec, Sort.by(Sort.Direction.DESC, "fechaPublicacion"))
                .stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public OfertaResponseDTO obtenerPublica(Integer id) {
        OfertaLaboral o = buscar(id);
        if (!o.isPublicada()) throw notFound(id); // no se filtra la existencia de borradores
        return toDto(o);
    }

    @Transactional(readOnly = true)
    public List<OfertaResponseDTO> listarTodas() {   // panel admin
        return repo.findAll(Sort.by(Sort.Direction.DESC, "createdAt"))
                .stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public OfertaResponseDTO obtener(Integer id) { return toDto(buscar(id)); }

    @Transactional
    public OfertaResponseDTO crear(OfertaRequestDTO dto) {
        OfertaLaboral o = new OfertaLaboral();
        aplicar(o, dto);
        return toDto(repo.save(o));
    }

    @Transactional
    public OfertaResponseDTO actualizar(Integer id, OfertaRequestDTO dto) {
        OfertaLaboral o = buscar(id);
        aplicar(o, dto);
        return toDto(repo.save(o));
    }

    @Transactional
    public OfertaResponseDTO publicar(Integer id, boolean publicar) {
        OfertaLaboral o = buscar(id);
        o.setPublicada(publicar);
        if (publicar) o.setFechaPublicacion(LocalDate.now());
        return toDto(repo.save(o));
    }

    @Transactional
    public void eliminar(Integer id) {
        repo.delete(buscar(id));
    }

    private void aplicar(OfertaLaboral o, OfertaRequestDTO d) {
        if (d.sueldoMin() != null && d.sueldoMax() != null && d.sueldoMin() > d.sueldoMax())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El sueldo mínimo no puede ser mayor al máximo");
        o.setCargo(d.cargo().trim());
        o.setCategoria(d.categoria().trim());
        o.setUbicacion(d.ubicacion().trim());
        o.setModalidad(d.modalidad());
        o.setCupos(d.cupos());
        o.setDescripcion(d.descripcion());
        o.setFunciones(d.funciones());
        o.setRequisitos(d.requisitos());
        o.setBeneficios(d.beneficios());
        o.setSueldoMin(d.sueldoMin());
        o.setSueldoMax(d.sueldoMax());
    }

    private OfertaLaboral buscar(Integer id) {
        return repo.findById(id).orElseThrow(() -> notFound(id));
    }
    private ResponseStatusException notFound(Integer id) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Oferta no encontrada con id: " + id);
    }
    private OfertaResponseDTO toDto(OfertaLaboral o) {
        return new OfertaResponseDTO(o.getId(), o.getCargo(), o.getCategoria(), o.getUbicacion(),
                o.getModalidad(), o.getFechaPublicacion(), o.getCupos(), o.getDescripcion(),
                o.getFunciones(), o.getRequisitos(), o.getBeneficios(), o.getSueldoMin(),
                o.getSueldoMax(), o.isPublicada());
    }
}