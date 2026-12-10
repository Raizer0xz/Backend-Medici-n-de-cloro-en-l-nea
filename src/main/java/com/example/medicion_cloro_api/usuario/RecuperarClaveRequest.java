package com.example.medicion_cloro_api.usuario;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RecuperarClaveRequest(
		@NotBlank @Email @Size(max = 180) String correo,
		@NotBlank @Pattern(regexp = "[A-Za-z0-9_-]{32}") String codigo,
		@NotBlank @Size(min = 8, max = 72) String claveNueva) {
}
