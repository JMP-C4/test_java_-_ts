package com.pos.inventario.controller;

import com.pos.inventario.dto.inventario.MovimientoRequest;
import com.pos.inventario.dto.inventario.MovimientoResponse;
import com.pos.inventario.service.InventarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventario")
@RequiredArgsConstructor
public class InventarioController {

	private final InventarioService inventarioService;

	@GetMapping("/movimientos")
	public List<MovimientoResponse> listar(
			@RequestParam(defaultValue = "50") int limite,
			@RequestParam(required = false) Long productoId) {
		return inventarioService.listar(limite, productoId);
	}

	@PostMapping("/movimientos")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<MovimientoResponse> registrar(@Valid @RequestBody MovimientoRequest request,
			Authentication authentication) {
		MovimientoResponse movimiento = inventarioService.registrar(request, authentication.getName());
		return ResponseEntity.status(HttpStatus.CREATED).body(movimiento);
	}
}
