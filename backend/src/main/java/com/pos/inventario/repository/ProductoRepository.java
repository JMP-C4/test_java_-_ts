package com.pos.inventario.repository;

import com.pos.inventario.entity.Producto;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProductoRepository extends JpaRepository<Producto, Long> {

	List<Producto> findByActivoTrueOrderByNombreAsc();

	Optional<Producto> findByCodigoBarras(String codigoBarras);

	Optional<Producto> findByIdAndActivoTrue(Long id);

	boolean existsByCodigoBarras(String codigoBarras);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select p from Producto p where p.id = :id")
	Optional<Producto> findByIdForUpdate(@Param("id") Long id);

	@Query("""
			select p from Producto p
			where p.activo = true
			  and (:q is null
			       or lower(p.nombre) like lower(concat('%', :q, '%'))
			       or p.codigoBarras like concat('%', :q, '%'))
			order by p.nombre
			""")
	List<Producto> buscar(@Param("q") String q);

	@Query("""
			select p from Producto p
			where p.activo = true and p.stock <= p.stockMinimo
			order by p.stock asc, p.nombre asc
			""")
	List<Producto> findStockBajo();

	@Query("select count(p) from Producto p where p.activo = true and p.stock <= p.stockMinimo")
	long countStockBajo();

	long countByActivoTrue();
}
