package com.pos.inventario.service;

import com.pos.inventario.dto.dashboard.DashboardResponse;
import com.pos.inventario.entity.Venta;
import com.pos.inventario.entity.enums.EstadoVenta;
import com.pos.inventario.repository.DetalleVentaRepository;
import com.pos.inventario.repository.ProductoRepository;
import com.pos.inventario.repository.VentaRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardService {

	private final VentaRepository ventaRepository;
	private final ProductoRepository productoRepository;
	private final DetalleVentaRepository detalleVentaRepository;
	private final ZoneId zona;

	public DashboardService(VentaRepository ventaRepository,
			ProductoRepository productoRepository,
			DetalleVentaRepository detalleVentaRepository,
			@Value("${app.zona-horaria:America/Bogota}") String zonaHoraria) {
		this.ventaRepository = ventaRepository;
		this.productoRepository = productoRepository;
		this.detalleVentaRepository = detalleVentaRepository;
		this.zona = ZoneId.of(zonaHoraria);
	}

	@Transactional(readOnly = true)
	public DashboardResponse resumen() {
		LocalDate hoy = LocalDate.now(zona);
		Instant inicioHoy = hoy.atStartOfDay(zona).toInstant();
		Instant inicioMes = hoy.withDayOfMonth(1).atStartOfDay(zona).toInstant();
		Instant ahora = Instant.now();

		long ventasHoy = ventaRepository.countByEstadoAndFechaAfter(EstadoVenta.COMPLETADA, inicioHoy);
		BigDecimal totalHoy = ventaRepository.sumTotalDesde(inicioHoy);
		long ventasMes = ventaRepository.countByEstadoAndFechaAfter(EstadoVenta.COMPLETADA, inicioMes);
		BigDecimal totalMes = ventaRepository.sumTotalDesde(inicioMes);

		Instant inicioSemana = hoy.minusDays(6).atStartOfDay(zona).toInstant();
		List<Venta> ventasSemana = ventaRepository.findByFechaBetweenOrderByFechaDesc(inicioSemana, ahora);
		Map<LocalDate, BigDecimal> totalesPorDia = new HashMap<>();
		Map<LocalDate, Long> conteosPorDia = new HashMap<>();
		for (Venta venta : ventasSemana) {
			if (venta.getEstado() != EstadoVenta.COMPLETADA) {
				continue;
			}
			LocalDate dia = venta.getFecha().atZone(zona).toLocalDate();
			totalesPorDia.merge(dia, venta.getTotal(), BigDecimal::add);
			conteosPorDia.merge(dia, 1L, Long::sum);
		}

		List<DashboardResponse.VentaDia> ultimos7Dias = new ArrayList<>();
		for (int i = 6; i >= 0; i--) {
			LocalDate dia = hoy.minusDays(i);
			ultimos7Dias.add(new DashboardResponse.VentaDia(
					dia.toString(),
					conteosPorDia.getOrDefault(dia, 0L),
					totalesPorDia.getOrDefault(dia, BigDecimal.ZERO)));
		}

		Instant inicioTop = hoy.minusDays(29).atStartOfDay(zona).toInstant();
		List<DashboardResponse.TopProducto> topProductos = detalleVentaRepository
				.topProductos(inicioTop, PageRequest.of(0, 5)).stream()
				.map(t -> new DashboardResponse.TopProducto(
						t.getNombre(),
						t.getCantidad() == null ? 0L : t.getCantidad(),
						t.getTotal() == null ? BigDecimal.ZERO : t.getTotal()))
				.toList();

		List<DashboardResponse.StockBajo> stockBajo = productoRepository.findStockBajo().stream()
				.limit(10)
				.map(p -> new DashboardResponse.StockBajo(p.getId(), p.getNombre(), p.getStock(),
						p.getStockMinimo()))
				.toList();

		return new DashboardResponse(
				ventasHoy,
				totalHoy,
				ventasMes,
				totalMes,
				productoRepository.countByActivoTrue(),
				productoRepository.countStockBajo(),
				ultimos7Dias,
				topProductos,
				stockBajo);
	}
}
