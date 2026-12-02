package com.example.medicion_cloro_api.medicion;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record MedicionResponse(
		Long id,
		Long puntoId,
		String nombrePunto,
		BigDecimal nivelCloroMgL,
		LocalDateTime fechaHora,
		EstadoCloro estado,
		DireccionDesviacion direccion,
		String registradaPor) {

	public static MedicionResponse desde(Medicion medicion) {
		return new MedicionResponse(
				medicion.getId(),
				medicion.getPunto().getId(),
				medicion.getPunto().getNombre(),
				medicion.getNivelCloroMgL(),
				medicion.getFechaHora(),
				medicion.getEstado(),
				medicion.getDireccion(),
				medicion.getRegistradaPor());
	}
}
