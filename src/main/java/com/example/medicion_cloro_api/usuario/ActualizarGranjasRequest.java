package com.example.medicion_cloro_api.usuario;

import jakarta.validation.constraints.NotNull;
import java.util.Set;

public record ActualizarGranjasRequest(
		@NotNull Long empresaId,
		@NotNull Set<@NotNull Long> granjasIds) {
}
