package com.pos.inventario.controller;

import com.pos.inventario.dto.categoria.CategoriaRequest;
import com.pos.inventario.dto.categoria.CategoriaResponse;
import com.pos.inventario.service.CategoriaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categorias")
@RequiredArgsConstructor
public class CategoriaController {

	private final CategoriaService categoriaService;

	@GetMapping
	public List<CategoriaResponse> listar() {
		return categoriaService.listar();
	}

	@GetMapping("/activas")
	public List<CategoriaResponse> listarActivas() {
		return categoriaService.listarActivas();
	}

	@PostMapping
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<CategoriaResponse> crear(@Valid @RequestBody CategoriaRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(categoriaService.crear(request));
	}

	@PutMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	public CategoriaResponse actualizar(@PathVariable Long id,
			@Valid @RequestBody CategoriaRequest request) {
		return categoriaService.actualizar(id, request);
	}

	@DeleteMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<Void> eliminar(@PathVariable Long id) {
		categoriaService.eliminar(id);
		return ResponseEntity.noContent().build();
	}
}
