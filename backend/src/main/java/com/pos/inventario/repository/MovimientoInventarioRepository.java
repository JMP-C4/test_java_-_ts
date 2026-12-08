package com.pos.inventario.repository;

import com.pos.inventario.entity.MovimientoInventario;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface MovimientoInventarioRepository extends JpaRepository<MovimientoInventario, Long> {

	@Query("""
			select m from MovimientoInventario m
			join fetch m.producto
			left join fetch m.usuario
			order by m.createdAt desc
			""")
	List<MovimientoInventario> findRecientes(Pageable pageable);

	@Query("""
			select m from MovimientoInventario m
			join fetch m.producto p
			left join fetch m.usuario
			where p.id = :productoId
			order by m.createdAt desc
			""")
	List<MovimientoInventario> findByProducto(@Param("productoId") Long productoId, Pageable pageable);
}
