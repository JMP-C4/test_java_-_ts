package com.pos.inventario.service;

import com.pos.inventario.dto.producto.ProductoRequest;
import com.pos.inventario.dto.producto.ProductoResponse;
import com.pos.inventario.entity.Categoria;
import com.pos.inventario.entity.MovimientoInventario;
import com.pos.inventario.entity.Producto;
import com.pos.inventario.entity.Usuario;
import com.pos.inventario.entity.enums.TipoMovimiento;
import com.pos.inventario.exception.ApiException;
import com.pos.inventario.repository.CategoriaRepository;
import com.pos.inventario.repository.MovimientoInventarioRepository;
import com.pos.inventario.repository.ProductoRepository;
import com.pos.inventario.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductoService {

	private final ProductoRepository productoRepository;
	private final CategoriaRepository categoriaRepository;
	private final MovimientoInventarioRepository movimientoRepository;
	private final UsuarioRepository usuarioRepository;

	@Transactional(readOnly = true)
	public List<ProductoResponse> listar(String q) {
		List<Producto> productos = (q == null || q.isBlank())
				? productoRepository.findByActivoTrueOrderByNombreAsc()
				: productoRepository.buscar(q.trim());
		return productos.stream().map(ProductoResponse::desde).toList();
	}

	@Transactional(readOnly = true)
	public ProductoResponse obtener(Long id) {
		return ProductoResponse.desde(buscarActivo(id));
	}

	@Transactional
	public ProductoResponse crear(ProductoRequest request, String username) {
		String codigo = request.codigoBarras().trim();
		if (productoRepository.existsByCodigoBarras(codigo)) {
			throw new ApiException(HttpStatus.CONFLICT, "Ya existe un producto con ese código de barras");
		}
		Producto producto = new Producto();
		aplicarDatos(producto, request);
		producto.setStock(request.stock());
		producto = productoRepository.save(producto);

		if (request.stock() > 0) {
			Usuario usuario = usuarioRepository.findByUsername(username).orElse(null);
			movimientoRepository.save(new MovimientoInventario(producto, TipoMovimiento.ENTRADA,
					request.stock(), 0, request.stock(), "Stock inicial", usuario));
		}
		return ProductoResponse.desde(producto);
	}

	@Transactional
	public ProductoResponse actualizar(Long id, ProductoRequest request) {
		Producto producto = buscarActivo(id);
		String codigo = request.codigoBarras().trim();
		if (!producto.getCodigoBarras().equals(codigo)
				&& productoRepository.existsByCodigoBarras(codigo)) {
			throw new ApiException(HttpStatus.CONFLICT, "Ya existe un producto con ese código de barras");
		}
		aplicarDatos(producto, request);
		// El stock no se modifica aquí: todo cambio pasa por inventario para mantener trazabilidad.
		return ProductoResponse.desde(producto);
	}

	@Transactional
	public void eliminar(Long id) {
		Producto producto = buscarActivo(id);
		producto.setActivo(false);
	}

	@Transactional(readOnly = true)
	public List<ProductoResponse> stockBajo() {
		return productoRepository.findStockBajo().stream().map(ProductoResponse::desde).toList();
	}

	private void aplicarDatos(Producto producto, ProductoRequest request) {
		producto.setCodigoBarras(request.codigoBarras().trim());
		producto.setNombre(request.nombre().trim());
		producto.setDescripcion(limpiar(request.descripcion()));
		producto.setPrecioCompra(request.precioCompra());
		producto.setPrecioVenta(request.precioVenta());
		producto.setStockMinimo(request.stockMinimo());

		if (request.categoriaId() == null) {
			producto.setCategoria(null);
		} else {
			Categoria categoria = categoriaRepository.findByIdAndActivoTrue(request.categoriaId())
					.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
							"La categoría seleccionada no existe o está inactiva"));
			producto.setCategoria(categoria);
		}
	}

	private Producto buscarActivo(Long id) {
		return productoRepository.findByIdAndActivoTrue(id)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Producto no encontrado"));
	}

	private String limpiar(String valor) {
		return valor == null || valor.isBlank() ? null : valor.trim();
	}
}
