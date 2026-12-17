package com.example.medicion_cloro_api.medicion;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record MedicionRequest(
		@NotNull Long puntoId,
		@NotNull @DecimalMin("0.0") @DecimalMax("20.0") @Digits(integer = 2, fraction = 3) BigDecimal nivelCloroMgL,
		LocalDateTime fechaHora,
		@DecimalMin("-10.0") @DecimalMax("100.0") @Digits(integer = 3, fraction = 2) BigDecimal temperaturaAguaC,
		@DecimalMin("-70.0") @DecimalMax("80.0") @Digits(integer = 2, fraction = 2) BigDecimal temperaturaAmbienteC,
		@DecimalMin("0.0") @DecimalMax("100.0") @Digits(integer = 3, fraction = 2) BigDecimal humedadPorcentaje,
		@DecimalMin("-90.0") @DecimalMax("90.0") Double latitud,
		@DecimalMin("-180.0") @DecimalMax("180.0") Double longitud,
		@DecimalMin("0.0") @DecimalMax("100000.0") Double precisionGpsMetros,
		@Size(max = 120) String instrumento,
		@Size(max = 120) String metodo,
		@Size(max = 1000) String observaciones,
		@Size(max = 30) String tipoCloro) {

	public MedicionRequest {
		// DATETIME(6) conserva microsegundos, aunque el dispositivo entregue nanosegundos.
		if (fechaHora != null) fechaHora = fechaHora.truncatedTo(java.time.temporal.ChronoUnit.MICROS);
	}

	public MedicionRequest(Long puntoId, BigDecimal nivelCloroMgL, LocalDateTime fechaHora,
			BigDecimal temperaturaAguaC, BigDecimal temperaturaAmbienteC, BigDecimal humedadPorcentaje,
			Double latitud, Double longitud, Double precisionGpsMetros,
			String instrumento, String metodo, String observaciones) {
		this(puntoId, nivelCloroMgL, fechaHora, temperaturaAguaC, temperaturaAmbienteC,
				humedadPorcentaje, latitud, longitud, precisionGpsMetros, instrumento, metodo, observaciones, null);
	}

	public MedicionRequest(Long puntoId, BigDecimal nivelCloroMgL, LocalDateTime fechaHora) {
		this(puntoId, nivelCloroMgL, fechaHora, null, null, null, null, null, null, null, null, null, null);
	}
}
