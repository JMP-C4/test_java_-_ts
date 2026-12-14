package com.pos.inventario.service;

import com.pos.inventario.dto.categoria.CategoriaRequest;
import com.pos.inventario.dto.categoria.CategoriaResponse;
import com.pos.inventario.entity.Categoria;
import com.pos.inventario.exception.ApiException;
import com.pos.inventario.repository.CategoriaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoriaService {

	private final CategoriaRepository categoriaRepository;

	@Transactional(readOnly = true)
	public List<CategoriaResponse> listar() {
		return categoriaRepository.findAllByOrderByNombreAsc().stream()
				.map(CategoriaResponse::desde)
				.toList();
	}

	@Transactional(readOnly = true)
	public List<CategoriaResponse> listarActivas() {
		return categoriaRepository.findByActivoTrueOrderByNombreAsc().stream()
				.map(CategoriaResponse::desde)
				.toList();
	}

	@Transactional
	public CategoriaResponse crear(CategoriaRequest request) {
		String nombre = request.nombre().trim();
		if (categoriaRepository.existsByNombreIgnoreCase(nombre)) {
			throw new ApiException(HttpStatus.CONFLICT, "Ya existe una categoría con ese nombre");
		}
		Categoria categoria = new Categoria(nombre, limpiar(request.descripcion()));
		if (request.activo() != null) {
			categoria.setActivo(request.activo());
		}
		return CategoriaResponse.desde(categoriaRepository.save(categoria));
	}

	@Transactional
	public CategoriaResponse actualizar(Long id, CategoriaRequest request) {
		Categoria categoria = categoriaRepository.findById(id)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Categoría no encontrada"));
		String nombre = request.nombre().trim();
		if (!categoria.getNombre().equalsIgnoreCase(nombre)
				&& categoriaRepository.existsByNombreIgnoreCase(nombre)) {
			throw new ApiException(HttpStatus.CONFLICT, "Ya existe una categoría con ese nombre");
		}
		categoria.setNombre(nombre);
		categoria.setDescripcion(limpiar(request.descripcion()));
		if (request.activo() != null) {
			categoria.setActivo(request.activo());
		}
		return CategoriaResponse.desde(categoria);
	}

	@Transactional
	public void eliminar(Long id) {
		Categoria categoria = categoriaRepository.findById(id)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Categoría no encontrada"));
		categoria.setActivo(false);
	}

	private String limpiar(String valor) {
		return valor == null || valor.isBlank() ? null : valor.trim();
	}
}
