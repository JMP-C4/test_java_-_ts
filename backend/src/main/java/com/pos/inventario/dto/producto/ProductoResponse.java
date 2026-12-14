package com.pos.inventario.dto.producto;

import com.pos.inventario.entity.Producto;

import java.math.BigDecimal;
import java.time.Instant;

public record ProductoResponse(
		Long id,
		String codigoBarras,
		String nombre,
		String descripcion,
		BigDecimal precioCompra,
		BigDecimal precioVenta,
		int stock,
		int stockMinimo,
		boolean activo,
		boolean stockBajo,
		Long categoriaId,
		String categoriaNombre,
		Instant createdAt,
		Instant updatedAt) {

	public static ProductoResponse desde(Producto p) {
		return new ProductoResponse(
				p.getId(),
				p.getCodigoBarras(),
				p.getNombre(),
				p.getDescripcion(),
				p.getPrecioCompra(),
				p.getPrecioVenta(),
				p.getStock(),
				p.getStockMinimo(),
				p.isActivo(),
				p.stockBajo(),
				p.getCategoria() != null ? p.getCategoria().getId() : null,
				p.getCategoria() != null ? p.getCategoria().getNombre() : null,
				p.getCreatedAt(),
				p.getUpdatedAt());
	}
}
