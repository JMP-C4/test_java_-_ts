package com.pos.inventario.service;

import com.pos.inventario.dto.usuario.UsuarioRequest;
import com.pos.inventario.dto.usuario.UsuarioResponse;
import com.pos.inventario.dto.usuario.UsuarioUpdateRequest;
import com.pos.inventario.entity.Usuario;
import com.pos.inventario.entity.enums.Rol;
import com.pos.inventario.exception.ApiException;
import com.pos.inventario.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UsuarioService {

	private final UsuarioRepository usuarioRepository;
	private final PasswordEncoder passwordEncoder;

	@Transactional(readOnly = true)
	public List<UsuarioResponse> listar() {
		return usuarioRepository.findAllByOrderByNombreAsc().stream()
				.map(UsuarioResponse::desde)
				.toList();
	}

	@Transactional
	public UsuarioResponse crear(UsuarioRequest request) {
		String username = request.username().trim();
		if (usuarioRepository.existsByUsernameIgnoreCase(username)) {
			throw new ApiException(HttpStatus.CONFLICT, "Ya existe un usuario con ese nombre de usuario");
		}
		Usuario usuario = new Usuario(username, passwordEncoder.encode(request.password()),
				request.nombre().trim(), request.rol());
		return UsuarioResponse.desde(usuarioRepository.save(usuario));
	}

	@Transactional
	public UsuarioResponse actualizar(Long id, UsuarioUpdateRequest request, String usernameActual) {
		Usuario usuario = usuarioRepository.findById(id)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));

		if (usuario.getUsername().equals(usernameActual)) {
			if (!request.activo()) {
				throw new ApiException(HttpStatus.BAD_REQUEST, "No puedes desactivar tu propio usuario");
			}
			if (request.rol() != Rol.ADMIN) {
				throw new ApiException(HttpStatus.BAD_REQUEST,
						"No puedes quitarte el rol de administrador");
			}
		}

		usuario.setNombre(request.nombre().trim());
		usuario.setRol(request.rol());
		usuario.setActivo(request.activo());

		if (request.password() != null && !request.password().isBlank()) {
			usuario.setPassword(passwordEncoder.encode(request.password()));
		}
		return UsuarioResponse.desde(usuario);
	}
}
