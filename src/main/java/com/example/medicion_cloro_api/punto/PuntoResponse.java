package com.example.medicion_cloro_api.punto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PuntoResponse(
		Long id,
		Long granjaId,
		String nombre,
		String ubicacion,
		String densidad,
		String codigo,
		String galpon,
		String tipo,
		BigDecimal nivelActual,
		LocalDateTime ultimaActualizacion,
		BigDecimal criticoBajo,
		BigDecimal normalBajo,
		BigDecimal normalAlto,
		BigDecimal criticoAlto) {

	public static PuntoResponse desde(Punto punto) {
		return new PuntoResponse(
				punto.getId(),
				punto.getGranja().getId(),
				punto.getNombre(),
				punto.getUbicacion(),
				punto.getDensidad(),
				punto.getCodigo(),
				punto.getGalpon(),
				punto.getTipo(),
				punto.getNivelActual(),
				punto.getActualizadoEn(),
				punto.getCriticoBajo(),
				punto.getNormalBajo(),
				punto.getNormalAlto(),
				punto.getCriticoAlto());
	}
}
