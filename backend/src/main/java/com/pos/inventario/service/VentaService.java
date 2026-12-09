package com.pos.inventario.service;

import com.pos.inventario.dto.venta.VentaRequest;
import com.pos.inventario.dto.venta.VentaResponse;
import com.pos.inventario.dto.venta.VentaResumenResponse;
import com.pos.inventario.entity.*;
import com.pos.inventario.entity.enums.EstadoCaja;
import com.pos.inventario.entity.enums.EstadoVenta;
import com.pos.inventario.entity.enums.MetodoPago;
import com.pos.inventario.entity.enums.TipoMovimiento;
import com.pos.inventario.exception.ApiException;
import com.pos.inventario.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@Service
@RequiredArgsConstructor
public class VentaService {

	private final VentaRepository ventaRepository;
	private final ProductoRepository productoRepository;
	private final MovimientoInventarioRepository movimientoRepository;
	private final UsuarioRepository usuarioRepository;
	private final CajaSesionRepository cajaRepository;

	@Transactional
	public VentaResponse registrar(VentaRequest request, String username) {
		Usuario usuario = usuarioRepository.findByUsername(username)
				.orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Usuario no encontrado"));
		CajaSesion caja = cajaRepository
				.findFirstByEstadoOrderByFechaAperturaDesc(EstadoCaja.ABIERTA)
				.orElseThrow(() -> new ApiException(HttpStatus.CONFLICT,
						"Debes abrir la caja antes de registrar una venta"));

		Map<Long, Integer> cantidades = new TreeMap<>();
		request.items().forEach(item ->
				cantidades.merge(item.productoId(), item.cantidad(), Integer::sum));

		Venta venta = new Venta();
		venta.setUsuario(usuario);
		venta.setCajaSesion(caja);
		venta.setMetodoPago(request.metodoPago());

		BigDecimal subtotal = BigDecimal.ZERO;
		for (Map.Entry<Long, Integer> entry : cantidades.entrySet()) {
			Producto producto = productoRepository.findByIdForUpdate(entry.getKey())
					.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
							"Producto no encontrado con id " + entry.getKey()));
			if (!producto.isActivo()) {
				throw new ApiException(HttpStatus.CONFLICT,
						"El producto " + producto.getNombre() + " está inactivo");
			}
			int cantidad = entry.getValue();
			if (!producto.tieneStock(cantidad)) {
				throw new ApiException(HttpStatus.CONFLICT,
						"Stock insuficiente de " + producto.getNombre()
								+ ". Disponible: " + producto.getStock());
			}

			BigDecimal linea = producto.getPrecioVenta().multiply(BigDecimal.valueOf(cantidad));
			DetalleVenta detalle = new DetalleVenta();
			detalle.setProducto(producto);
			detalle.setCodigoProducto(producto.getCodigoBarras());
			detalle.setNombreProducto(producto.getNombre());
			detalle.setCantidad(cantidad);
			detalle.setPrecioUnitario(producto.getPrecioVenta());
			detalle.setSubtotal(linea);
			venta.agregarDetalle(detalle);

			subtotal = subtotal.add(linea);
		}

		BigDecimal descuento = request.descuento() == null ? BigDecimal.ZERO : request.descuento();
		if (descuento.compareTo(subtotal) > 0) {
			throw new ApiException(HttpStatus.BAD_REQUEST,
					"El descuento no puede superar el subtotal");
		}
		BigDecimal total = subtotal.subtract(descuento);

		BigDecimal recibido;
		BigDecimal cambio;
		BigDecimal efectivoNeto;
		BigDecimal digitalNeto;
		if (request.metodoPago() == MetodoPago.EFECTIVO) {
			if (request.montoRecibido() == null) {
				throw new ApiException(HttpStatus.BAD_REQUEST,
						"El monto recibido es obligatorio cuando el pago es en efectivo");
			}
			if (request.montoRecibido().compareTo(total) < 0) {
				throw new ApiException(HttpStatus.BAD_REQUEST,
						"El monto recibido es menor al total de la venta");
			}
			recibido = request.montoRecibido();
			cambio = recibido.subtract(total);
			efectivoNeto = total;
			digitalNeto = BigDecimal.ZERO;
		} else if (request.metodoPago() == MetodoPago.MIXTO) {
			BigDecimal efec = request.montoEfectivo();
			BigDecimal dig = request.montoDigital();
			if (efec == null || dig == null
					|| efec.compareTo(BigDecimal.ZERO) <= 0
					|| dig.compareTo(BigDecimal.ZERO) <= 0) {
				throw new ApiException(HttpStatus.BAD_REQUEST,
						"En pago mixto debes indicar montos mayores a cero en efectivo y medio digital");
			}
			if (dig.compareTo(total) > 0) {
				throw new ApiException(HttpStatus.BAD_REQUEST,
						"El monto digital no puede superar el total de la venta");
			}
			recibido = efec.add(dig);
			if (recibido.compareTo(total) < 0) {
				throw new ApiException(HttpStatus.BAD_REQUEST,
						"La suma de efectivo y pago digital es menor al total de la venta");
			}
			cambio = recibido.subtract(total);
			efectivoNeto = total.subtract(dig);
			digitalNeto = dig;
		} else {
			recibido = total;
			cambio = BigDecimal.ZERO;
			efectivoNeto = BigDecimal.ZERO;
			digitalNeto = total;
		}

		venta.setSubtotal(subtotal);
		venta.setDescuento(descuento);
		venta.setTotal(total);
		venta.setMontoRecibido(recibido);
		venta.setMontoEfectivo(efectivoNeto);
		venta.setMontoDigital(digitalNeto);
		venta.setCambio(cambio);
		venta.setNota(request.nota() != null && !request.nota().isBlank() ? request.nota().trim() : null);
		ventaRepository.save(venta);
		venta.setNumero(String.format("V-%06d", venta.getId()));

		for (DetalleVenta detalle : venta.getDetalles()) {
			Producto producto = detalle.getProducto();
			int anterior = producto.getStock();
			int nuevo = anterior - detalle.getCantidad();
			producto.setStock(nuevo);
			movimientoRepository.save(new MovimientoInventario(producto, TipoMovimiento.SALIDA,
					detalle.getCantidad(), anterior, nuevo, "Venta " + venta.getNumero(), usuario));
		}

		return VentaResponse.desde(venta);
	}

	@Transactional(readOnly = true)
	public List<VentaResumenResponse> listar(int limite) {
		int tamanio = Math.min(Math.max(limite, 1), 200);
		return ventaRepository.findAllByOrderByFechaDesc(PageRequest.of(0, tamanio)).stream()
				.map(VentaResumenResponse::desde)
				.toList();
	}

	@Transactional(readOnly = true)
	public VentaResponse obtener(Long id) {
		return VentaResponse.desde(ventaRepository.findByIdConDetalles(id)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Venta no encontrada")));
	}

	@Transactional
	public VentaResponse anular(Long id, String motivo, String username) {
		Venta venta = ventaRepository.findByIdConDetalles(id)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Venta no encontrada"));
		if (venta.getEstado() == EstadoVenta.ANULADA) {
			throw new ApiException(HttpStatus.CONFLICT, "La venta ya está anulada");
		}
		if (venta.getCajaSesion() == null
				|| venta.getCajaSesion().getEstado() != EstadoCaja.ABIERTA) {
			throw new ApiException(HttpStatus.CONFLICT,
					"Solo se pueden anular ventas de una caja que siga abierta");
		}

		Usuario usuario = usuarioRepository.findByUsername(username)
				.orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Usuario no encontrado"));

		for (DetalleVenta detalle : venta.getDetalles()) {
			Producto producto = productoRepository.findByIdForUpdate(detalle.getProducto().getId())
					.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
							"Producto no encontrado"));
			int anterior = producto.getStock();
			int nuevo = anterior + detalle.getCantidad();
			producto.setStock(nuevo);
			movimientoRepository.save(new MovimientoInventario(producto, TipoMovimiento.ENTRADA,
					detalle.getCantidad(), anterior, nuevo,
					"Anulación venta " + venta.getNumero(), usuario));
		}

		venta.setEstado(EstadoVenta.ANULADA);
		venta.setFechaAnulacion(Instant.now());
		venta.setUsuarioAnulacion(usuario);
		venta.setMotivoAnulacion((motivo == null || motivo.isBlank())
				? "Anulación manual"
				: motivo.trim());

		return VentaResponse.desde(venta);
	}
}
