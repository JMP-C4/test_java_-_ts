package com.pos.inventario.dto.caja;

import java.math.BigDecimal;
import java.time.Instant;

public record CajaResponse(
		Long id,
		String estado,
		String usuario,
		Instant fechaApertura,
		Instant fechaCierre,
		BigDecimal montoInicial,
		BigDecimal ventasEfectivo,
		BigDecimal ventasOtros,
		BigDecimal totalVentas,
		long numeroVentas,
		BigDecimal montoEsperado,
		BigDecimal montoDeclarado,
		BigDecimal diferencia) {
}
