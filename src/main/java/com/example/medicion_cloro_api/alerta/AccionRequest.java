package com.example.medicion_cloro_api.alerta;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AccionRequest(@NotBlank @Size(max = 1000) String descripcion) {
}
