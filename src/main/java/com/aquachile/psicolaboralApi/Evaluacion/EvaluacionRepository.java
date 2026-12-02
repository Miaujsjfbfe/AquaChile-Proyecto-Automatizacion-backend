package com.aquachile.psicolaboralApi.Evaluacion;

import com.aquachile.psicolaboralApi.Enum.EstadoEvaluacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.time.LocalDateTime;

public interface EvaluacionRepository extends JpaRepository<Evaluacion, Integer>,
        JpaSpecificationExecutor<Evaluacion> {
    boolean existsBySolicitudId(Integer solicitudId);
    boolean existsByEvaluadorIdAndFechaEvaluacion(Integer evaluadorId, LocalDateTime fecha);
    boolean existsByEvaluadorIdAndFechaEvaluacionAndIdNot(Integer evaluadorId, LocalDateTime fecha, Integer id);
    long countByEstadoEvaluacion(EstadoEvaluacion estado);
}