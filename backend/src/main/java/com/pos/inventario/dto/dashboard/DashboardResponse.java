package com.pos.inventario.dto.dashboard;

import java.math.BigDecimal;
import java.util.List;

public record DashboardResponse(
		long ventasHoy,
		BigDecimal totalHoy,
		long ventasMes,
		BigDecimal totalMes,
		long productosActivos,
		long productosBajoStock,
		List<VentaDia> ultimos7Dias,
		List<TopProducto> topProductos,
		List<StockBajo> stockBajo) {

	public record VentaDia(String fecha, long cantidad, BigDecimal total) {
	}

	public record TopProducto(String nombre, long cantidad, BigDecimal total) {
	}

	public record StockBajo(Long id, String nombre, int stock, int stockMinimo) {
	}
}
