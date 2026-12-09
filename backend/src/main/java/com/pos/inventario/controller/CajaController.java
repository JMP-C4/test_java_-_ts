package com.pos.inventario.controller;

import com.pos.inventario.dto.caja.AbrirCajaRequest;
import com.pos.inventario.dto.caja.CajaResponse;
import com.pos.inventario.dto.caja.CerrarCajaRequest;
import com.pos.inventario.service.CajaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/caja")
@RequiredArgsConstructor
public class CajaController {

	private final CajaService cajaService;

	@GetMapping("/actual")
	public ResponseEntity<CajaResponse> actual() {
		Optional<CajaResponse> caja = cajaService.actual();
		return caja.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.noContent().build());
	}

	@PostMapping("/abrir")
	public ResponseEntity<CajaResponse> abrir(@Valid @RequestBody AbrirCajaRequest request,
			Authentication authentication) {
		return ResponseEntity.status(HttpStatus.CREATED)
				.body(cajaService.abrir(request, authentication.getName()));
	}

	@PostMapping("/cerrar")
	public CajaResponse cerrar(@Valid @RequestBody CerrarCajaRequest request) {
		return cajaService.cerrar(request);
	}

	@GetMapping("/historial")
	public List<CajaResponse> historial() {
		return cajaService.historial();
	}
}
