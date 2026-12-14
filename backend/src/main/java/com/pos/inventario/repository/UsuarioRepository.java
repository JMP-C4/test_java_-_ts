package com.pos.inventario.repository;

import com.pos.inventario.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

	Optional<Usuario> findByUsername(String username);

	boolean existsByUsernameIgnoreCase(String username);

	List<Usuario> findAllByOrderByNombreAsc();
}
