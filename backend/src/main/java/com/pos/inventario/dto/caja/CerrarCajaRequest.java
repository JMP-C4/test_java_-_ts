package com.pos.inventario.dto.caja;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record CerrarCajaRequest(
		@NotNull(message = "El monto declarado es obligatorio")
		@DecimalMin(value = "0.00", message = "El monto declarado no puede ser negativo")
		BigDecimal montoDeclarado) {
}
