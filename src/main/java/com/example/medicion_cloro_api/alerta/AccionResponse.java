package com.example.medicion_cloro_api.alerta;

import java.time.LocalDateTime;

public record AccionResponse(
		Long id,
		Long alertaId,
		Long puntoId,
		Long medicionId,
		String descripcion,
		String responsable,
		LocalDateTime fechaHora,
		String estado) {

	public static AccionResponse desde(Accion accion) {
		return new AccionResponse(
				accion.getId(),
				accion.getAlerta().getId(),
				accion.getAlerta().getPunto().getId(),
				accion.getMedicion().getId(),
				accion.getDescripcion(),
				accion.getResponsable(),
				accion.getFechaHora(),
				accion.getEstado());
	}
}
