package com.pos.inventario.repository;

import com.pos.inventario.entity.DetalleVenta;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public interface DetalleVentaRepository extends JpaRepository<DetalleVenta, Long> {

	@Query("""
			select d.nombreProducto as nombre,
			       sum(d.cantidad) as cantidad,
			       sum(d.subtotal) as total
			from DetalleVenta d
			where d.venta.estado = com.pos.inventario.entity.enums.EstadoVenta.COMPLETADA
			  and d.venta.fecha >= :desde
			group by d.nombreProducto
			order by sum(d.cantidad) desc
			""")
	List<TopProducto> topProductos(@Param("desde") Instant desde, Pageable pageable);

	interface TopProducto {
		String getNombre();

		Long getCantidad();

		BigDecimal getTotal();
	}
}
