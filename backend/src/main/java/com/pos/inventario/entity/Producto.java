package com.pos.inventario.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "productos", indexes = {
		@Index(name = "idx_producto_nombre", columnList = "nombre"),
		@Index(name = "idx_producto_codigo", columnList = "codigo_barras")
})
@Getter
@Setter
@NoArgsConstructor
public class Producto {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "codigo_barras", nullable = false, unique = true, length = 60)
	private String codigoBarras;

	@Column(nullable = false, length = 150)
	private String nombre;

	@Column(length = 255)
	private String descripcion;

	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal precioCompra = BigDecimal.ZERO;

	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal precioVenta = BigDecimal.ZERO;

	@Column(nullable = false)
	private int stock = 0;

	@Column(nullable = false)
	private int stockMinimo = 0;

	@Column(nullable = false)
	private boolean activo = true;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "categoria_id")
	private Categoria categoria;

	@Column(nullable = false, updatable = false)
	private Instant createdAt;

	@Column(nullable = false)
	private Instant updatedAt;

	@PrePersist
	void prePersist() {
		createdAt = Instant.now();
		updatedAt = createdAt;
	}

	@PreUpdate
	void preUpdate() {
		updatedAt = Instant.now();
	}

	public boolean tieneStock(int cantidad) {
		return stock >= cantidad;
	}

	public boolean stockBajo() {
		return stock <= stockMinimo;
	}
}
