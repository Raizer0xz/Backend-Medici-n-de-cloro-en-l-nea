package com.example.medicion_cloro_api.granja;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record GranjaRequest(
	@NotNull Long empresaId,
	@NotBlank @Size(max = 120) String nombre,
	@Size(max = 500) String logoUrl,
	@Size(max = 255) String ubicacion,
	@DecimalMin("-90.0") @DecimalMax("90.0") BigDecimal latitud,
	@DecimalMin("-180.0") @DecimalMax("180.0") BigDecimal longitud) { }