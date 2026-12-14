package com.pos.inventario.dto.venta;

import jakarta.validation.constraints.Size;

public record AnularVentaRequest(
		@Size(max = 255, message = "El motivo no puede superar 255 caracteres")
		String motivo) {
}
