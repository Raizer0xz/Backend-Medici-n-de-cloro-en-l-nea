package com.example.medicion_cloro_api.usuario;

public record AuthResponse(String token, String tipo, long expiraEnSegundos, UsuarioResponse usuario) {
}
