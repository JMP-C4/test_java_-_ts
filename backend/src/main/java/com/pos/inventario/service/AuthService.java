package com.pos.inventario.service;

import com.pos.inventario.dto.auth.LoginRequest;
import com.pos.inventario.dto.auth.LoginResponse;
import com.pos.inventario.dto.auth.UsuarioSesion;
import com.pos.inventario.entity.Usuario;
import com.pos.inventario.exception.ApiException;
import com.pos.inventario.repository.UsuarioRepository;
import com.pos.inventario.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

	private final AuthenticationManager authenticationManager;
	private final UsuarioRepository usuarioRepository;
	private final JwtService jwtService;

	@Transactional(readOnly = true)
	public LoginResponse login(LoginRequest request) {
		String username = request.username().trim();
		try {
			authenticationManager.authenticate(
					new UsernamePasswordAuthenticationToken(username, request.password()));
		} catch (AuthenticationException ex) {
			throw new ApiException(HttpStatus.UNAUTHORIZED, "Usuario o contraseña incorrectos");
		}

		Usuario usuario = usuarioRepository.findByUsername(username)
				.orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Usuario no encontrado"));

		return new LoginResponse(jwtService.generarToken(usuario), sesion(usuario));
	}

	@Transactional(readOnly = true)
	public UsuarioSesion me(String username) {
		Usuario usuario = usuarioRepository.findByUsername(username)
				.orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Usuario no encontrado"));
		return sesion(usuario);
	}

	private UsuarioSesion sesion(Usuario usuario) {
		return new UsuarioSesion(usuario.getId(), usuario.getUsername(), usuario.getNombre(),
				usuario.getRol());
	}
}
