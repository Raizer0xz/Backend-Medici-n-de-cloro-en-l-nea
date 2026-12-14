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
		String registradaPor,
		BigDecimal temperaturaAguaC,
		BigDecimal temperaturaAmbienteC,
		BigDecimal humedadPorcentaje,
		BigDecimal latitud,
		BigDecimal longitud,
		BigDecimal precisionGpsMetros,
		String instrumento,
		String metodo,
		String observaciones,
		LocalDateTime recibidaEn,
		Long version,
		String tipoCloro) {

	public static MedicionResponse desde(Medicion medicion) {
		return new MedicionResponse(
				medicion.getId(), medicion.getPunto().getId(), medicion.getPunto().getNombre(),
				medicion.getNivelCloroMgL(), medicion.getFechaHora(), medicion.getEstado(),
				medicion.getDireccion(), medicion.getRegistradaPor(), medicion.getTemperaturaAguaC(),
				medicion.getTemperaturaAmbienteC(), medicion.getHumedadPorcentaje(), medicion.getLatitud(),
				medicion.getLongitud(), medicion.getPrecisionGpsMetros(), medicion.getInstrumento(),
				medicion.getMetodo(), medicion.getObservaciones(), medicion.getRecibidaEn(), medicion.getVersion(), medicion.getTipoCloro());
	}
}