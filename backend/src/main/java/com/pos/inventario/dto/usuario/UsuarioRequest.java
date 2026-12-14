package com.pos.inventario.dto.usuario;

import com.pos.inventario.entity.enums.Rol;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UsuarioRequest(
		@NotBlank(message = "El usuario es obligatorio")
		@Size(max = 50, message = "El usuario no puede superar 50 caracteres")
		String username,

		@NotBlank(message = "La contraseña es obligatoria")
		@Size(min = 6, max = 100, message = "La contraseña debe tener entre 6 y 100 caracteres")
		String password,

		@NotBlank(message = "El nombre es obligatorio")
		@Size(max = 120, message = "El nombre no puede superar 120 caracteres")
		String nombre,

		@NotNull(message = "El rol es obligatorio")
		Rol rol) {
}
