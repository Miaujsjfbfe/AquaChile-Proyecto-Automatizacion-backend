package com.aquachile.psicolaboralApi.OfertaLaboral;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface OfertaRepository extends JpaRepository<OfertaLaboral, Integer>,
        JpaSpecificationExecutor<OfertaLaboral> {}