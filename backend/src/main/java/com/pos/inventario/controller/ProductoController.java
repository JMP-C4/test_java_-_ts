package com.pos.inventario.controller;

import com.pos.inventario.dto.producto.ProductoRequest;
import com.pos.inventario.dto.producto.ProductoResponse;
import com.pos.inventario.service.ProductoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/productos")
@RequiredArgsConstructor
public class ProductoController {

	private final ProductoService productoService;

	@GetMapping
	public List<ProductoResponse> listar(@RequestParam(required = false) String q) {
		return productoService.listar(q);
	}

	@GetMapping("/stock-bajo")
	public List<ProductoResponse> stockBajo() {
		return productoService.stockBajo();
	}

	@GetMapping("/{id}")
	public ProductoResponse obtener(@PathVariable Long id) {
		return productoService.obtener(id);
	}

	@PostMapping
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<ProductoResponse> crear(@Valid @RequestBody ProductoRequest request,
			Authentication authentication) {
		ProductoResponse producto = productoService.crear(request, authentication.getName());
		return ResponseEntity.status(HttpStatus.CREATED).body(producto);
	}

	@PutMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	public ProductoResponse actualizar(@PathVariable Long id,
			@Valid @RequestBody ProductoRequest request) {
		return productoService.actualizar(id, request);
	}

	@DeleteMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<Void> eliminar(@PathVariable Long id) {
		productoService.eliminar(id);
		return ResponseEntity.noContent().build();
	}
}
