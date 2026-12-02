package com.example.medicion_cloro_api.granja;

public record GranjaResponse(Long id, String nombre) {

	public static GranjaResponse desde(Granja granja) {
		return new GranjaResponse(granja.getId(), granja.getNombre());
	}
}
