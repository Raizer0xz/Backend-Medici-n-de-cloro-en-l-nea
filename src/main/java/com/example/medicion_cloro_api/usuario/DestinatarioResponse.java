package com.example.medicion_cloro_api.usuario;

public record DestinatarioResponse(long id, String nombre, String correo, String whatsapp,
		boolean recibeMediciones, boolean recibeInformes, boolean recibeAlertas,
		boolean correoHabilitado, boolean whatsappHabilitado) {

	public static DestinatarioResponse desde(DestinatarioInforme item) {
		return new DestinatarioResponse(item.getId(), item.getNombre(), item.getCorreo(), item.getWhatsapp(),
				item.isRecibeMediciones(), item.isRecibeInformes(), item.isRecibeAlertas(),
				item.isCorreoHabilitado(), item.isWhatsappHabilitado());
	}
}
