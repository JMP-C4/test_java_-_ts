package com.pos.inventario.exception;

import java.time.Instant;
import java.util.Map;

public record ApiError(
		Instant timestamp,
		int status,
		String error,
		String message,
		String path,
		Map<String, String> detalles) {

	public static ApiError de(int status, String error, String message, String path) {
		return new ApiError(Instant.now(), status, error, message, path, null);
	}
}
