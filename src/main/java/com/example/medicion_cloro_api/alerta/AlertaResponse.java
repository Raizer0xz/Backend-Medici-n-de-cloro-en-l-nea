package com.example.medicion_cloro_api.alerta;

import com.example.medicion_cloro_api.medicion.DireccionDesviacion;
import com.example.medicion_cloro_api.medicion.EstadoCloro;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AlertaResponse(
		Long id,
		Long puntoId,
		Long granjaId,
		String puntoNombre,
		BigDecimal nivelCloro,
		EstadoCloro estado,
		LocalDateTime fechaHora,
		boolean atendida,
		DireccionDesviacion direccion,
		String cerradaPor,
		Long medicionId,
		Long medicionVerificadaId,
		boolean tieneAccion) {

	public static AlertaResponse desde(Alerta alerta, boolean tieneAccion) {
		return new AlertaResponse(
				alerta.getId(),
				alerta.getPunto().getId(),
				alerta.getPunto().getGranja().getId(),
				alerta.getPunto().getNombre(),
				alerta.getNivel(),
				alerta.getEstado(),
				alerta.getFechaHora(),
				alerta.isAtendida(),
				alerta.getDireccion(),
				alerta.getCerradaPor(),
				alerta.getMedicion().getId(),
				alerta.getMedicionVerificada() == null ? null : alerta.getMedicionVerificada().getId(),
				tieneAccion);
	}
}
