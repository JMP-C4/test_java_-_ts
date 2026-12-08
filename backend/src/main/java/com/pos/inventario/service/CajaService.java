package com.pos.inventario.service;

import com.pos.inventario.dto.caja.AbrirCajaRequest;
import com.pos.inventario.dto.caja.CajaResponse;
import com.pos.inventario.dto.caja.CerrarCajaRequest;
import com.pos.inventario.entity.CajaSesion;
import com.pos.inventario.entity.Usuario;
import com.pos.inventario.entity.enums.EstadoCaja;
import com.pos.inventario.entity.enums.EstadoVenta;
import com.pos.inventario.entity.enums.MetodoPago;
import com.pos.inventario.exception.ApiException;
import com.pos.inventario.repository.CajaSesionRepository;
import com.pos.inventario.repository.UsuarioRepository;
import com.pos.inventario.repository.VentaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CajaService {

	private final CajaSesionRepository cajaRepository;
	private final VentaRepository ventaRepository;
	private final UsuarioRepository usuarioRepository;

	@Transactional(readOnly = true)
	public Optional<CajaResponse> actual() {
		return cajaRepository.findFirstByEstadoOrderByFechaAperturaDesc(EstadoCaja.ABIERTA)
				.map(this::mapear);
	}

	@Transactional
	public CajaResponse abrir(AbrirCajaRequest request, String username) {
		if (cajaRepository.existsByEstado(EstadoCaja.ABIERTA)) {
			throw new ApiException(HttpStatus.CONFLICT, "Ya hay una caja abierta");
		}
		Usuario usuario = usuarioRepository.findByUsername(username)
				.orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Usuario no encontrado"));
		CajaSesion caja = new CajaSesion();
		caja.setUsuarioApertura(usuario);
		caja.setMontoInicial(request.montoInicial());
		return mapear(cajaRepository.save(caja));
	}

	@Transactional
	public CajaResponse cerrar(CerrarCajaRequest request) {
		CajaSesion caja = cajaRepository.findFirstByEstadoOrderByFechaAperturaDesc(EstadoCaja.ABIERTA)
				.orElseThrow(() -> new ApiException(HttpStatus.CONFLICT, "No hay una caja abierta"));

		BigDecimal efectivo = ventaRepository.sumTotalPorCajaYMetodo(caja.getId(), MetodoPago.EFECTIVO);
		BigDecimal esperado = caja.getMontoInicial().add(efectivo);

		caja.setMontoEsperado(esperado);
		caja.setMontoDeclarado(request.montoDeclarado());
		caja.setDiferencia(request.montoDeclarado().subtract(esperado));
		caja.setFechaCierre(Instant.now());
		caja.setEstado(EstadoCaja.CERRADA);
		return mapear(caja);
	}

	@Transactional(readOnly = true)
	public List<CajaResponse> historial() {
		return cajaRepository.findAllByOrderByFechaAperturaDesc().stream()
				.map(this::mapear)
				.toList();
	}

	private CajaResponse mapear(CajaSesion caja) {
		BigDecimal efectivo = ventaRepository.sumTotalPorCajaYMetodo(caja.getId(), MetodoPago.EFECTIVO);
		BigDecimal total = ventaRepository.sumTotalPorCaja(caja.getId());
		BigDecimal otros = total.subtract(efectivo);
		BigDecimal esperado = caja.getMontoInicial().add(efectivo);
		long numeroVentas = ventaRepository.countByCajaSesionIdAndEstado(caja.getId(),
				EstadoVenta.COMPLETADA);

		return new CajaResponse(
				caja.getId(),
				caja.getEstado().name(),
				caja.getUsuarioApertura().getNombre(),
				caja.getFechaApertura(),
				caja.getFechaCierre(),
				caja.getMontoInicial(),
				efectivo,
				otros,
				total,
				numeroVentas,
				esperado,
				caja.getMontoDeclarado(),
				caja.getDiferencia());
	}
}
