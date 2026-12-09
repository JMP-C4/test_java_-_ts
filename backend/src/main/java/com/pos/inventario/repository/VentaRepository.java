package com.pos.inventario.repository;

import com.pos.inventario.entity.Venta;
import com.pos.inventario.entity.enums.EstadoVenta;
import com.pos.inventario.entity.enums.MetodoPago;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface VentaRepository extends JpaRepository<Venta, Long> {

	@Query("""
			select distinct v from Venta v
			left join fetch v.detalles d
			left join fetch d.producto
			join fetch v.usuario
			where v.id = :id
			""")
	Optional<Venta> findByIdConDetalles(@Param("id") Long id);

	Page<Venta> findAllByOrderByFechaDesc(Pageable pageable);

	List<Venta> findByFechaBetweenOrderByFechaDesc(Instant desde, Instant hasta);

	long countByEstadoAndFechaAfter(EstadoVenta estado, Instant desde);

	@Query("""
			select coalesce(sum(v.total), 0) from Venta v
			where v.estado = com.pos.inventario.entity.enums.EstadoVenta.COMPLETADA
			  and v.fecha >= :desde
			""")
	BigDecimal sumTotalDesde(@Param("desde") Instant desde);

	@Query("""
			select coalesce(sum(v.total), 0) from Venta v
			where v.estado = com.pos.inventario.entity.enums.EstadoVenta.COMPLETADA
			  and v.cajaSesion.id = :cajaId
			  and v.metodoPago = :metodo
			""")
	BigDecimal sumTotalPorCajaYMetodo(@Param("cajaId") Long cajaId, @Param("metodo") MetodoPago metodo);

	@Query("""
			select coalesce(sum(v.montoEfectivo), 0) from Venta v
			where v.estado = com.pos.inventario.entity.enums.EstadoVenta.COMPLETADA
			  and v.cajaSesion.id = :cajaId
			""")
	BigDecimal sumEfectivoPorCaja(@Param("cajaId") Long cajaId);

	@Query("""
			select coalesce(sum(v.total), 0) from Venta v
			where v.estado = com.pos.inventario.entity.enums.EstadoVenta.COMPLETADA
			  and v.cajaSesion.id = :cajaId
			""")
	BigDecimal sumTotalPorCaja(@Param("cajaId") Long cajaId);

	long countByCajaSesionIdAndEstado(Long cajaId, EstadoVenta estado);
}
