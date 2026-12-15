package com.example.medicion_cloro_api.usuario;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PerfilRequest(
		@NotBlank @Size(max = 120) String nombre,
		@NotBlank @Size(max = 180) String direccion,
		@Size(max = 30) String telefono) {
}
