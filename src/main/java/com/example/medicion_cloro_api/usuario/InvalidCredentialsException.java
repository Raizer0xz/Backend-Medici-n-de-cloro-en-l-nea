package com.example.medicion_cloro_api.usuario;

public class InvalidCredentialsException extends RuntimeException {

	public InvalidCredentialsException() {
		super("Correo o contraseña incorrectos.");
	}
}
