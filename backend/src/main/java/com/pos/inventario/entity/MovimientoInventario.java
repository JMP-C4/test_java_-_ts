package com.pos.inventario.entity;

import com.pos.inventario.entity.enums.TipoMovimiento;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "movimientos_inventario", indexes = {
		@Index(name = "idx_movimiento_producto", columnList = "producto_id"),
		@Index(name = "idx_movimiento_fecha", columnList = "created_at")
})
@Getter
@Setter
@NoArgsConstructor
public class MovimientoInventario {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "producto_id", nullable = false)
	private Producto producto;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private TipoMovimiento tipo;

	@Column(nullable = false)
	private int cantidad;

	@Column(nullable = false)
	private int stockAnterior;

	@Column(nullable = false)
	private int stockNuevo;

	@Column(length = 255)
	private String motivo;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "usuario_id")
	private Usuario usuario;

	@Column(nullable = false, updatable = false)
	private Instant createdAt = Instant.now();

	public MovimientoInventario(Producto producto, TipoMovimiento tipo, int cantidad,
			int stockAnterior, int stockNuevo, String motivo, Usuario usuario) {
		this.producto = producto;
		this.tipo = tipo;
		this.cantidad = cantidad;
		this.stockAnterior = stockAnterior;
		this.stockNuevo = stockNuevo;
		this.motivo = motivo;
		this.usuario = usuario;
	}
}
