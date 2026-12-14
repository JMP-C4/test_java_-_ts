package com.pos.inventario.dto.venta;

import java.math.BigDecimal;

public record DetalleVentaResponse(
		Long productoId,
		String codigoProducto,
		String nombreProducto,
		int cantidad,
		BigDecimal precioUnitario,
		BigDecimal subtotal) {
}
