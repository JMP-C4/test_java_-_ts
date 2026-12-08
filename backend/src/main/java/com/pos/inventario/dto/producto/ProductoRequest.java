package com.pos.inventario.dto.producto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ProductoRequest(
		@NotBlank(message = "El código de barras es obligatorio")
		@Size(max = 60, message = "El código no puede superar 60 caracteres")
		String codigoBarras,

		@NotBlank(message = "El nombre es obligatorio")
		@Size(max = 150, message = "El nombre no puede superar 150 caracteres")
		String nombre,

		@Size(max = 255, message = "La descripción no puede superar 255 caracteres")
		String descripcion,

		@NotNull(message = "El precio de compra es obligatorio")
		@DecimalMin(value = "0.00", message = "El precio de compra no puede ser negativo")
		BigDecimal precioCompra,

		@NotNull(message = "El precio de venta es obligatorio")
		@DecimalMin(value = "0.01", message = "El precio de venta debe ser mayor a cero")
		BigDecimal precioVenta,

		@Min(value = 0, message = "El stock no puede ser negativo")
		int stock,

		@Min(value = 0, message = "El stock mínimo no puede ser negativo")
		int stockMinimo,

		Long categoriaId) {
}
