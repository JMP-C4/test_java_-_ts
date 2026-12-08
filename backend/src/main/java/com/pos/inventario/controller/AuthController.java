package com.pos.inventario.controller;

import com.pos.inventario.dto.auth.LoginRequest;
import com.pos.inventario.dto.auth.LoginResponse;
import com.pos.inventario.dto.auth.UsuarioSesion;
import com.pos.inventario.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

	private final AuthService authService;

	@PostMapping("/login")
	public LoginResponse login(@Valid @RequestBody LoginRequest request) {
		return authService.login(request);
	}

	@GetMapping("/me")
	public UsuarioSesion me(Authentication authentication) {
		return authService.me(authentication.getName());
	}
}
