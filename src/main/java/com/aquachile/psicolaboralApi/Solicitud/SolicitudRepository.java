package com.aquachile.psicolaboralApi.Solicitud;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface SolicitudRepository extends JpaRepository<Solicitud, Integer>, JpaSpecificationExecutor<Solicitud> {

    boolean existsByCandidatoIdAndOfertaId(Integer candidatoId, Integer ofertaId);
}
