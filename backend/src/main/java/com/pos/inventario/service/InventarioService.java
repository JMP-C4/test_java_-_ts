package com.pos.inventario.service;

import com.pos.inventario.dto.inventario.MovimientoRequest;
import com.pos.inventario.dto.inventario.MovimientoResponse;
import com.pos.inventario.entity.MovimientoInventario;
import com.pos.inventario.entity.Producto;
import com.pos.inventario.entity.Usuario;
import com.pos.inventario.entity.enums.TipoMovimiento;
import com.pos.inventario.exception.ApiException;
import com.pos.inventario.repository.MovimientoInventarioRepository;
import com.pos.inventario.repository.ProductoRepository;
import com.pos.inventario.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class InventarioService {

	private final ProductoRepository productoRepository;
	private final MovimientoInventarioRepository movimientoRepository;
	private final UsuarioRepository usuarioRepository;

	@Transactional
	public MovimientoResponse registrar(MovimientoRequest request, String username) {
		Producto producto = productoRepository.findByIdForUpdate(request.productoId())
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Producto no encontrado"));

		int cantidad = request.cantidad();
		if (request.tipo() != TipoMovimiento.AJUSTE && cantidad <= 0) {
			throw new ApiException(HttpStatus.BAD_REQUEST,
					"La cantidad debe ser mayor a cero para entradas y salidas");
		}

		int anterior = producto.getStock();
		int nuevo = switch (request.tipo()) {
			case ENTRADA -> anterior + cantidad;
			case SALIDA -> {
				int resultado = anterior - cantidad;
				if (resultado < 0) {
					throw new ApiException(HttpStatus.CONFLICT,
							"Stock insuficiente. Disponible: " + anterior);
				}
				yield resultado;
			}
			case AJUSTE -> cantidad;
		};

		producto.setStock(nuevo);
		Usuario usuario = usuarioRepository.findByUsername(username).orElse(null);
		String motivo = (request.motivo() == null || request.motivo().isBlank())
				? motivoPorDefecto(request.tipo())
				: request.motivo().trim();

		MovimientoInventario movimiento = new MovimientoInventario(producto, request.tipo(),
				cantidad, anterior, nuevo, motivo, usuario);
		return MovimientoResponse.desde(movimientoRepository.save(movimiento));
	}

	@Transactional(readOnly = true)
	public List<MovimientoResponse> listar(int limite, Long productoId) {
		int tamanio = Math.min(Math.max(limite, 1), 200);
		PageRequest pageable = PageRequest.of(0, tamanio);
		List<MovimientoInventario> movimientos = (productoId == null)
				? movimientoRepository.findRecientes(pageable)
				: movimientoRepository.findByProducto(productoId, pageable);
		return movimientos.stream().map(MovimientoResponse::desde).toList();
	}

	private String motivoPorDefecto(TipoMovimiento tipo) {
		return switch (tipo) {
			case ENTRADA -> "Entrada de inventario";
			case SALIDA -> "Salida de inventario";
			case AJUSTE -> "Ajuste de inventario";
		};
	}
}
