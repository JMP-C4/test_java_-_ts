package com.pos.inventario.service;

import com.pos.inventario.dto.caja.AbrirCajaRequest;
import com.pos.inventario.dto.caja.CajaResponse;
import com.pos.inventario.dto.caja.CerrarCajaRequest;
import com.pos.inventario.dto.venta.ItemVentaRequest;
import com.pos.inventario.dto.venta.VentaRequest;
import com.pos.inventario.dto.venta.VentaResponse;
import com.pos.inventario.entity.Producto;
import com.pos.inventario.entity.enums.EstadoCaja;
import com.pos.inventario.entity.enums.EstadoVenta;
import com.pos.inventario.entity.enums.MetodoPago;
import com.pos.inventario.exception.ApiException;
import com.pos.inventario.repository.ProductoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class VentaYCajaServiceTests {

	@Autowired
	private VentaService ventaService;

	@Autowired
	private CajaService cajaService;

	@Autowired
	private ProductoRepository productoRepository;

	private Producto obtenerProductoPorCodigo(String codigo) {
		return productoRepository.findByCodigoBarras(codigo)
				.orElseThrow(() -> new IllegalStateException("Producto seed no encontrado: " + codigo));
	}

	@Test
	void registrarVenta_fallaSiNoHayCajaAbierta() {
		Producto producto = obtenerProductoPorCodigo("7702001000011");
		VentaRequest request = new VentaRequest(
				List.of(new ItemVentaRequest(producto.getId(), 1)),
				MetodoPago.EFECTIVO,
				BigDecimal.ZERO,
				new BigDecimal("5000"));

		ApiException ex = assertThrows(ApiException.class,
				() -> ventaService.registrar(request, "cajero"));
		assertEquals(HttpStatus.CONFLICT, ex.getStatus());
	}

	@Test
	void registrarVenta_descuentaStockYCalculaCambio() {
		cajaService.abrir(new AbrirCajaRequest(new BigDecimal("50000")), "cajero");
		Producto producto = obtenerProductoPorCodigo("7702001000011");
		int stockInicial = producto.getStock();

		VentaRequest request = new VentaRequest(
				List.of(new ItemVentaRequest(producto.getId(), 2)),
				MetodoPago.EFECTIVO,
				new BigDecimal("500"),
				new BigDecimal("5000"));

		VentaResponse respuesta = ventaService.registrar(request, "cajero");

		assertNotNull(respuesta.numero());
		assertEquals(0, new BigDecimal("4000").compareTo(respuesta.subtotal()));
		assertEquals(0, new BigDecimal("3500").compareTo(respuesta.total()));
		assertEquals(0, new BigDecimal("1500").compareTo(respuesta.cambio()));

		Producto actualizado = productoRepository.findById(producto.getId()).orElseThrow();
		assertEquals(stockInicial - 2, actualizado.getStock());
	}

	@Test
	void registrarVenta_fallaPorStockInsuficiente() {
		cajaService.abrir(new AbrirCajaRequest(new BigDecimal("20000")), "cajero");
		Producto producto = obtenerProductoPorCodigo("7702004000025"); // stock seed: 3

		VentaRequest request = new VentaRequest(
				List.of(new ItemVentaRequest(producto.getId(), producto.getStock() + 1)),
				MetodoPago.TARJETA,
				BigDecimal.ZERO,
				null);

		ApiException ex = assertThrows(ApiException.class,
				() -> ventaService.registrar(request, "cajero"));
		assertEquals(HttpStatus.CONFLICT, ex.getStatus());
	}

	@Test
	void anularVenta_devuelveStockYMarcaAnulada() {
		cajaService.abrir(new AbrirCajaRequest(new BigDecimal("50000")), "admin");
		Producto producto = obtenerProductoPorCodigo("7702001000028");
		int stockInicial = producto.getStock();

		VentaResponse venta = ventaService.registrar(new VentaRequest(
				List.of(new ItemVentaRequest(producto.getId(), 3)),
				MetodoPago.TRANSFERENCIA,
				BigDecimal.ZERO,
				null), "cajero");

		assertEquals(stockInicial - 3, productoRepository.findById(producto.getId()).orElseThrow().getStock());

		VentaResponse anulada = ventaService.anular(venta.id(), "Error en pedido", "admin");
		assertEquals(EstadoVenta.ANULADA, anulada.estado());
		assertEquals(stockInicial, productoRepository.findById(producto.getId()).orElseThrow().getStock());
	}

	@Test
	void cerrarCaja_calculaEsperadoYDiferenciaConVentasEnEfectivo() {
		cajaService.abrir(new AbrirCajaRequest(new BigDecimal("100000")), "cajero");
		Producto producto = obtenerProductoPorCodigo("7702001000011"); // 2000 COP

		ventaService.registrar(new VentaRequest(
				List.of(new ItemVentaRequest(producto.getId(), 2)),
				MetodoPago.EFECTIVO,
				BigDecimal.ZERO,
				new BigDecimal("5000")), "cajero");

		ventaService.registrar(new VentaRequest(
				List.of(new ItemVentaRequest(producto.getId(), 1)),
				MetodoPago.TARJETA,
				BigDecimal.ZERO,
				null), "cajero");

		CajaResponse cierre = cajaService.cerrar(new CerrarCajaRequest(new BigDecimal("103500")));

		assertEquals(EstadoCaja.CERRADA.name(), cierre.estado());
		assertEquals(0, new BigDecimal("104000").compareTo(cierre.montoEsperado()));
		assertEquals(0, new BigDecimal("-500").compareTo(cierre.diferencia()));
		assertEquals(2L, cierre.numeroVentas());
	}

	@Test
	void registrarVentaMixta_calculaCambioYSumaEfectivoNetoEnCaja() {
		cajaService.abrir(new AbrirCajaRequest(new BigDecimal("50000")), "cajero");
		Producto producto = obtenerProductoPorCodigo("7702001000011"); // 2000 COP

		VentaResponse venta = ventaService.registrar(new VentaRequest(
				List.of(new ItemVentaRequest(producto.getId(), 2)), // total 4000
				MetodoPago.MIXTO,
				BigDecimal.ZERO,
				null,
				new BigDecimal("3000"),
				new BigDecimal("2000")), "cajero");

		assertEquals(MetodoPago.MIXTO, venta.metodoPago());
		assertEquals(0, new BigDecimal("5000").compareTo(venta.montoRecibido()));
		assertEquals(0, new BigDecimal("2000").compareTo(venta.montoEfectivo()));
		assertEquals(0, new BigDecimal("2000").compareTo(venta.montoDigital()));
		assertEquals(0, new BigDecimal("1000").compareTo(venta.cambio()));

		CajaResponse cierre = cajaService.cerrar(new CerrarCajaRequest(new BigDecimal("52000")));
		assertEquals(0, new BigDecimal("52000").compareTo(cierre.montoEsperado()));
		assertEquals(0, BigDecimal.ZERO.compareTo(cierre.diferencia()));
	}

	@Test
	void registrarVentaMixta_fallaSiSumaEsMenorAlTotal() {
		cajaService.abrir(new AbrirCajaRequest(new BigDecimal("50000")), "cajero");
		Producto producto = obtenerProductoPorCodigo("7702001000011"); // 2000 COP

		VentaRequest request = new VentaRequest(
				List.of(new ItemVentaRequest(producto.getId(), 2)), // total 4000
				MetodoPago.MIXTO,
				BigDecimal.ZERO,
				null,
				new BigDecimal("1500"),
				new BigDecimal("2000"));

		ApiException ex = assertThrows(ApiException.class,
				() -> ventaService.registrar(request, "cajero"));
		assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
	}

	@Test
	void registrarVenta_guardaNotaRecortada() {
		cajaService.abrir(new AbrirCajaRequest(new BigDecimal("50000")), "cajero");
		Producto producto = obtenerProductoPorCodigo("7702001000011");

		VentaResponse venta = ventaService.registrar(new VentaRequest(
				List.of(new ItemVentaRequest(producto.getId(), 1)),
				MetodoPago.TARJETA,
				BigDecimal.ZERO,
				null,
				null,
				null,
				"  Cliente Juan Pérez  "), "cajero");

		assertEquals("Cliente Juan Pérez", venta.nota());
	}
}
