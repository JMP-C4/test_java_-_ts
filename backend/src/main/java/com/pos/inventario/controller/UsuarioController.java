package com.pos.inventario.controller;

import com.pos.inventario.dto.usuario.UsuarioRequest;
import com.pos.inventario.dto.usuario.UsuarioResponse;
import com.pos.inventario.dto.usuario.UsuarioUpdateRequest;
import com.pos.inventario.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class UsuarioController {

	private final UsuarioService usuarioService;

	@GetMapping
	public List<UsuarioResponse> listar() {
		return usuarioService.listar();
	}

	@PostMapping
	public ResponseEntity<UsuarioResponse> crear(@Valid @RequestBody UsuarioRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(usuarioService.crear(request));
	}

	@PutMapping("/{id}")
	public UsuarioResponse actualizar(@PathVariable Long id,
			@Valid @RequestBody UsuarioUpdateRequest request,
			Authentication authentication) {
		return usuarioService.actualizar(id, request, authentication.getName());
	}
}
