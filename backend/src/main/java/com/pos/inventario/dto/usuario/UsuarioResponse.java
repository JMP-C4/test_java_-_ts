package com.pos.inventario.dto.usuario;

import com.pos.inventario.entity.Usuario;
import com.pos.inventario.entity.enums.Rol;

import java.time.Instant;

public record UsuarioResponse(
		Long id,
		String username,
		String nombre,
		Rol rol,
		boolean activo,
		Instant createdAt) {

	public static UsuarioResponse desde(Usuario u) {
		return new UsuarioResponse(u.getId(), u.getUsername(), u.getNombre(), u.getRol(),
				u.isActivo(), u.getCreatedAt());
	}
}
