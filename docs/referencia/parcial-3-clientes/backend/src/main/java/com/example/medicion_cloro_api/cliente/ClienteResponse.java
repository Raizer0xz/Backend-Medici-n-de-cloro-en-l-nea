package com.example.medicion_cloro_api.cliente;

public record ClienteResponse(
		String rut,
		String nombre,
		String direccion) {

	static ClienteResponse desde(Cliente cliente) {
		return new ClienteResponse(
				cliente.getRut(),
				cliente.getNombre(),
				cliente.getDireccion());
	}
}
