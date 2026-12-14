package com.pos.inventario.dto.venta;

import com.pos.inventario.entity.Venta;
import com.pos.inventario.entity.enums.EstadoVenta;
import com.pos.inventario.entity.enums.MetodoPago;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record VentaResponse(
		Long id,
		String numero,
		Instant fecha,
		String cajero,
		Long cajaId,
		EstadoVenta estado,
		MetodoPago metodoPago,
		BigDecimal subtotal,
		BigDecimal descuento,
		BigDecimal total,
		BigDecimal montoRecibido,
		BigDecimal montoEfectivo,
		BigDecimal montoDigital,
		BigDecimal cambio,
		List<DetalleVentaResponse> detalles,
		Instant fechaAnulacion,
		String usuarioAnulacion,
		String motivoAnulacion,
		String nota) {

	public static VentaResponse desde(Venta v) {
		List<DetalleVentaResponse> detalles = v.getDetalles().stream()
				.map(d -> new DetalleVentaResponse(
						d.getProducto().getId(),
						d.getCodigoProducto(),
						d.getNombreProducto(),
						d.getCantidad(),
						d.getPrecioUnitario(),
						d.getSubtotal()))
				.toList();
		return new VentaResponse(
				v.getId(),
				v.getNumero(),
				v.getFecha(),
				v.getUsuario().getNombre(),
				v.getCajaSesion() != null ? v.getCajaSesion().getId() : null,
				v.getEstado(),
				v.getMetodoPago(),
				v.getSubtotal(),
				v.getDescuento(),
				v.getTotal(),
				v.getMontoRecibido(),
				v.getMontoEfectivo(),
				v.getMontoDigital(),
				v.getCambio(),
				detalles,
				v.getFechaAnulacion(),
				v.getUsuarioAnulacion() != null ? v.getUsuarioAnulacion().getNombre() : null,
				v.getMotivoAnulacion(),
				v.getNota());
	}
}
