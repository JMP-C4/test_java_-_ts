package com.pos.inventario.repository;

import com.pos.inventario.entity.CajaSesion;
import com.pos.inventario.entity.enums.EstadoCaja;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CajaSesionRepository extends JpaRepository<CajaSesion, Long> {

	Optional<CajaSesion> findFirstByEstadoOrderByFechaAperturaDesc(EstadoCaja estado);

	boolean existsByEstado(EstadoCaja estado);

	List<CajaSesion> findAllByOrderByFechaAperturaDesc();
}
