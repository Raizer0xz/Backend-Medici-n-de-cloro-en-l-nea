package com.example.medicion_cloro_api.usuario;

import jakarta.validation.constraints.NotNull;

public record ActualizarRolRequest(@NotNull Long empresaId, @NotNull RolUsuario rol) {
}
