package com.pos.inventario.dto.venta;

import com.pos.inventario.entity.Venta;
import com.pos.inventario.entity.enums.EstadoVenta;
import com.pos.inventario.entity.enums.MetodoPago;

import java.math.BigDecimal;
import java.time.Instant;

public record VentaResumenResponse(
		Long id,
		String numero,
		Instant fecha,
		String cajero,
		EstadoVenta estado,
		MetodoPago metodoPago,
		BigDecimal total,
		int cantidadItems) {

	public static VentaResumenResponse desde(Venta v) {
		int items = v.getDetalles().stream().mapToInt(d -> d.getCantidad()).sum();
		return new VentaResumenResponse(v.getId(), v.getNumero(), v.getFecha(),
				v.getUsuario().getNombre(), v.getEstado(), v.getMetodoPago(), v.getTotal(), items);
	}
}
