package com.pos.inventario.entity;

import com.pos.inventario.entity.enums.EstadoCaja;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "caja_sesiones")
@Getter
@Setter
@NoArgsConstructor
public class CajaSesion {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "usuario_apertura_id", nullable = false)
	private Usuario usuarioApertura;

	@Column(nullable = false, updatable = false)
	private Instant fechaApertura = Instant.now();

	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal montoInicial = BigDecimal.ZERO;

	private Instant fechaCierre;

	@Column(precision = 12, scale = 2)
	private BigDecimal montoEsperado;

	@Column(precision = 12, scale = 2)
	private BigDecimal montoDeclarado;

	@Column(precision = 12, scale = 2)
	private BigDecimal diferencia;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private EstadoCaja estado = EstadoCaja.ABIERTA;
}
