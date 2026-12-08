package com.pos.inventario.dto.auth;

import com.pos.inventario.entity.enums.Rol;

public record UsuarioSesion(
		Long id,
		String username,
		String nombre,
		Rol rol) {
}
