package com.example.medicion_cloro_api.punto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record PuntoRequest(
		@NotNull Long granjaId,
		@NotBlank @Size(max = 100) String nombre,
		@Size(max = 150) String ubicacion,
		@NotBlank @Size(max = 50) String densidad,
		@NotBlank @Size(max = 30) String codigo,
		@NotBlank @Size(max = 100) String galpon,
		@NotBlank @Size(max = 50) String tipo,
		@DecimalMin("0.0") BigDecimal criticoBajo,
		@DecimalMin("0.0") BigDecimal normalBajo,
		@DecimalMin("0.0") BigDecimal normalAlto,
		@DecimalMin("0.0") BigDecimal criticoAlto) {
}
