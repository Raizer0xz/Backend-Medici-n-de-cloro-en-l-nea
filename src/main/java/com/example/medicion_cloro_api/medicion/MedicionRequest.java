package com.example.medicion_cloro_api.medicion;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record MedicionRequest(
		@NotNull Long puntoId,
		@NotNull @DecimalMin("0.0") @DecimalMax("20.0") @Digits(integer = 2, fraction = 3) BigDecimal nivelCloroMgL,
		LocalDateTime fechaHora) {
}
