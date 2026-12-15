package com.example.medicion_cloro_api.usuario;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record DestinatarioRequest(
		@NotBlank @Size(max = 120) String nombre,
		@Email @Size(max = 180) String correo,
		@Pattern(regexp = "^\\+[1-9]\\d{7,14}$") String whatsapp,
		boolean recibeMediciones,
		boolean recibeInformes,
		boolean recibeAlertas,
		boolean correoHabilitado,
		boolean whatsappHabilitado) {

	@AssertTrue(message = "Ingresa un correo o número de WhatsApp.")
	public boolean isContactoValido() {
		return presente(correo) || presente(whatsapp);
	}

	@AssertTrue(message = "Cada canal activo necesita su dato de contacto.")
	public boolean isCanalesValidos() {
		return (!correoHabilitado || presente(correo)) && (!whatsappHabilitado || presente(whatsapp));
	}

	@AssertTrue(message = "Selecciona al menos un tipo de información.")
	public boolean isTipoSeleccionado() {
		return recibeMediciones || recibeInformes || recibeAlertas;
	}

	private static boolean presente(String value) { return value != null && !value.isBlank(); }
}
