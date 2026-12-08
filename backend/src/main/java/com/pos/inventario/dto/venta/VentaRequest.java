package com.pos.inventario.dto.venta;

import com.pos.inventario.entity.enums.MetodoPago;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

public record VentaRequest(
		@NotEmpty(message = "La venta debe tener al menos un producto")
		List<@Valid ItemVentaRequest> items,

		@NotNull(message = "El método de pago es obligatorio")
		MetodoPago metodoPago,

		@DecimalMin(value = "0.00", message = "El descuento no puede ser negativo")
		BigDecimal descuento,

		@DecimalMin(value = "0.00", message = "El monto recibido no puede ser negativo")
		BigDecimal montoRecibido,

		@DecimalMin(value = "0.00", message = "El monto en efectivo no puede ser negativo")
		BigDecimal montoEfectivo,

		@DecimalMin(value = "0.00", message = "El monto digital no puede ser negativo")
		BigDecimal montoDigital,

		@Size(max = 255, message = "La nota no puede superar 255 caracteres")
		String nota) {

	public VentaRequest(List<ItemVentaRequest> items, MetodoPago metodoPago,
			BigDecimal descuento, BigDecimal montoRecibido) {
		this(items, metodoPago, descuento, montoRecibido, null, null, null);
	}

	public VentaRequest(List<ItemVentaRequest> items, MetodoPago metodoPago,
			BigDecimal descuento, BigDecimal montoRecibido,
			BigDecimal montoEfectivo, BigDecimal montoDigital) {
		this(items, metodoPago, descuento, montoRecibido, montoEfectivo, montoDigital, null);
	}
}
