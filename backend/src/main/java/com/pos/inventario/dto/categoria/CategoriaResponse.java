package com.pos.inventario.dto.categoria;

import com.pos.inventario.entity.Categoria;

public record CategoriaResponse(
		Long id,
		String nombre,
		String descripcion,
		boolean activo) {

	public static CategoriaResponse desde(Categoria c) {
		return new CategoriaResponse(c.getId(), c.getNombre(), c.getDescripcion(), c.isActivo());
	}
}
