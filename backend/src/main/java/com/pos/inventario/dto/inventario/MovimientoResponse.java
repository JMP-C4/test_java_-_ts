package com.pos.inventario.dto.inventario;

import com.pos.inventario.entity.MovimientoInventario;
import com.pos.inventario.entity.enums.TipoMovimiento;

import java.time.Instant;

public record MovimientoResponse(
		Long id,
		Long productoId,
		String productoNombre,
		TipoMovimiento tipo,
		int cantidad,
		int stockAnterior,
		int stockNuevo,
		String motivo,
		String usuario,
		Instant fecha) {

	public static MovimientoResponse desde(MovimientoInventario m) {
		return new MovimientoResponse(
				m.getId(),
				m.getProducto().getId(),
				m.getProducto().getNombre(),
				m.getTipo(),
				m.getCantidad(),
				m.getStockAnterior(),
				m.getStockNuevo(),
				m.getMotivo(),
				m.getUsuario() != null ? m.getUsuario().getNombre() : "Sistema",
				m.getCreatedAt());
	}
}
