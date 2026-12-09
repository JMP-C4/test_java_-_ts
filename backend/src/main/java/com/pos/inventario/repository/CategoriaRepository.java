package com.pos.inventario.repository;

import com.pos.inventario.entity.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

	List<Categoria> findAllByOrderByNombreAsc();

	List<Categoria> findByActivoTrueOrderByNombreAsc();

	Optional<Categoria> findByIdAndActivoTrue(Long id);

	boolean existsByNombreIgnoreCase(String nombre);
}
