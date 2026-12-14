package com.pos.inventario.dto.inventario;

import com.pos.inventario.entity.enums.TipoMovimiento;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record MovimientoRequest(
		@NotNull(message = "El producto es obligatorio") Long productoId,

		@NotNull(message = "El tipo de movimiento es obligatorio") TipoMovimiento tipo,

		@NotNull(message = "La cantidad es obligatoria")
		@Min(value = 0, message = "La cantidad no puede ser negativa")
		Integer cantidad,

		@Size(max = 255, message = "El motivo no puede superar 255 caracteres")
		String motivo) {
}
