package com.pos.inventario.entity;

import com.pos.inventario.entity.enums.Rol;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "usuarios")
@Getter
@Setter
@NoArgsConstructor
public class Usuario {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, unique = true, length = 50)
	private String username;

	@Column(nullable = false)
	private String password;

	@Column(nullable = false, length = 120)
	private String nombre;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private Rol rol;

	@Column(nullable = false)
	private boolean activo = true;

	@Column(nullable = false, updatable = false)
	private Instant createdAt = Instant.now();

	public Usuario(String username, String password, String nombre, Rol rol) {
		this.username = username;
		this.password = password;
		this.nombre = nombre;
		this.rol = rol;
	}
}
