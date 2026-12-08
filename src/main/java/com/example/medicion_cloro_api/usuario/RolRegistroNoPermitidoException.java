package com.example.medicion_cloro_api.usuario;

public class RolRegistroNoPermitidoException extends RuntimeException {

	public RolRegistroNoPermitidoException() {
		super("El registro público solo permite crear cuentas OPERARIO o AUDITOR.");
	}
}
