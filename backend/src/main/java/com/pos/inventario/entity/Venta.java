package com.pos.inventario.entity;

import com.pos.inventario.entity.enums.EstadoVenta;
import com.pos.inventario.entity.enums.MetodoPago;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "ventas", indexes = {
		@Index(name = "idx_venta_fecha", columnList = "fecha"),
		@Index(name = "idx_venta_estado", columnList = "estado")
})
@Getter
@Setter
@NoArgsConstructor
public class Venta {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(unique = true, length = 30)
	private String numero;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "usuario_id", nullable = false)
	private Usuario usuario;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "caja_sesion_id")
	private CajaSesion cajaSesion;

	@Column(nullable = false, updatable = false)
	private Instant fecha = Instant.now();

	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal subtotal = BigDecimal.ZERO;

	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal descuento = BigDecimal.ZERO;

	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal total = BigDecimal.ZERO;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private MetodoPago metodoPago;

	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal montoRecibido = BigDecimal.ZERO;

	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal montoEfectivo = BigDecimal.ZERO;

	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal montoDigital = BigDecimal.ZERO;

	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal cambio = BigDecimal.ZERO;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private EstadoVenta estado = EstadoVenta.COMPLETADA;

	private Instant fechaAnulacion;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "usuario_anulacion_id")
	private Usuario usuarioAnulacion;

	@Column(length = 255)
	private String motivoAnulacion;

	@Column(length = 255)
	private String nota;

	@OneToMany(mappedBy = "venta", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<DetalleVenta> detalles = new ArrayList<>();

	public void agregarDetalle(DetalleVenta detalle) {
		detalle.setVenta(this);
		detalles.add(detalle);
	}
}
