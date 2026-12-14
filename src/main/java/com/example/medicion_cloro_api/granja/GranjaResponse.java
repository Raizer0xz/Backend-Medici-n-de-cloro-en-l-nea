package com.example.medicion_cloro_api.granja;

import java.math.BigDecimal;

public record GranjaResponse(Long id, String nombre, Long empresaId, String empresaNombre,
		String logoUrl, String ubicacion, BigDecimal latitud, BigDecimal longitud) {
	public static GranjaResponse desde(Granja granja) {
		var empresa = granja.getEmpresa();
		return new GranjaResponse(granja.getId(), granja.getNombre(), empresa == null ? null : empresa.getId(),
			empresa == null ? null : empresa.getNombre(), granja.getLogoUrl(), granja.getUbicacion(),
			granja.getLatitud(), granja.getLongitud());
	}
}