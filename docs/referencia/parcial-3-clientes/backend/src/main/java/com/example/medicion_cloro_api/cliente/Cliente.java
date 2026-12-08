package com.example.medicion_cloro_api.cliente;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "cliente")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Cliente {
	@Id
	@Column(nullable = false, length = 20)
	private String rut;

	@Column(nullable = false, length = 120)
	private String nombre;

	@Column(nullable = false, length = 180)
	private String direccion;

	public Cliente(String rut, String nombre, String direccion) {
		this.rut = rut;
		this.nombre = nombre;
		this.direccion = direccion;
	}
}
