package com.pos.inventario.controller;

import com.pos.inventario.dto.venta.AnularVentaRequest;
import com.pos.inventario.dto.venta.VentaRequest;
import com.pos.inventario.dto.venta.VentaResponse;
import com.pos.inventario.dto.venta.VentaResumenResponse;
import com.pos.inventario.service.VentaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ventas")
@RequiredArgsConstructor
public class VentaController {

	private final VentaService ventaService;

	@PostMapping
	public ResponseEntity<VentaResponse> registrar(@Valid @RequestBody VentaRequest request,
			Authentication authentication) {
		VentaResponse venta = ventaService.registrar(request, authentication.getName());
		return ResponseEntity.status(HttpStatus.CREATED).body(venta);
	}

	@GetMapping
	public List<VentaResumenResponse> listar(@RequestParam(defaultValue = "50") int limite) {
		return ventaService.listar(limite);
	}

	@GetMapping("/{id}")
	public VentaResponse obtener(@PathVariable Long id) {
		return ventaService.obtener(id);
	}

	@PostMapping("/{id}/anular")
	@PreAuthorize("hasRole('ADMIN')")
	public VentaResponse anular(@PathVariable Long id,
			@Valid @RequestBody(required = false) AnularVentaRequest request,
			Authentication authentication) {
		String motivo = request != null ? request.motivo() : null;
		return ventaService.anular(id, motivo, authentication.getName());
	}
}
