package com.example.medicion_cloro_api.empresa;

import java.math.BigDecimal;

public record EmpresaResponse(Long id, String nombre, String logoUrl, String ubicacion,
		BigDecimal latitud, BigDecimal longitud) {
	public static EmpresaResponse desde(Empresa empresa) {
		return new EmpresaResponse(empresa.getId(), empresa.getNombre(), empresa.getLogoUrl(),
			empresa.getUbicacion(), empresa.getLatitud(), empresa.getLongitud());
	}
}