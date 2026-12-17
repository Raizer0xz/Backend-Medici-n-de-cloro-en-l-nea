package com.example.medicion_cloro_api.usuario;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CambiarCredencialesRequest(
		@NotBlank @Size(max = 72) String claveActual,
		@Email @Size(max = 180) String correoNuevo,
		@Size(min = 8, max = 72) String claveNueva) {
}
