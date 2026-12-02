package com.example.medicion_cloro_api.usuario;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.Set;

public record RegistroRequest(
		@NotBlank @Size(max = 120) String nombre,
		@NotBlank @Email @Size(max = 180) String correo,
		@NotBlank @Size(max = 180) String direccion,
		@NotBlank @Size(min = 8, max = 72) String clave,
		@NotNull RolUsuario rol,
		@NotEmpty Set<@NotNull Long> granjasIds) {
}
