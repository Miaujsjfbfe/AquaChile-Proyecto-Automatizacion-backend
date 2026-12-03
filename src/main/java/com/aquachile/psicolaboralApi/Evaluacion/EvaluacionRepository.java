package com.aquachile.psicolaboralApi.Evaluacion;

import com.aquachile.psicolaboralApi.Enum.EstadoEvaluacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

public interface EvaluacionRepository extends JpaRepository<Evaluacion, Integer>,
        JpaSpecificationExecutor<Evaluacion> {
    boolean existsBySolicitudId(Integer solicitudId);


    @Query("""
    select count(e) > 0 from Evaluacion e
    where e.evaluador.id = :evaluadorId
      and e.fechaEvaluacion = :fecha
      and e.estadoEvaluacion <> com.aquachile.psicolaboralApi.Enum.EstadoEvaluacion.CANCELADA
      and e.id <> :excluirId
      and e.horaInicio < :fin and e.horaFin > :inicio
""")
    boolean existeSolape(@Param("evaluadorId") Integer evaluadorId, @Param("fecha") LocalDate fecha,
                         @Param("inicio") LocalTime inicio, @Param("fin") LocalTime fin,
                         @Param("excluirId") Integer excluirId);

    long countByEstadoEvaluacion(EstadoEvaluacion estado);

    List<Evaluacion> findByEvaluadorIdAndFechaEvaluacionAndEstadoEvaluacionNot(
            Integer evaluadorId, LocalDate fecha, EstadoEvaluacion estado);
}