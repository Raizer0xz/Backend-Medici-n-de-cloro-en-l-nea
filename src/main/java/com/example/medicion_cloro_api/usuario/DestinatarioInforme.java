package com.example.medicion_cloro_api.usuario;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Index;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "destinatarios_informe", indexes = @Index(name = "ix_destinatarios_usuario", columnList = "usuario_id"))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class DestinatarioInforme {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "usuario_id", nullable = false)
	private Usuario usuario;

	@Column(nullable = false, length = 120)
	private String nombre;

	@Column(length = 180)
	private String correo;

	@Column(length = 20)
	private String whatsapp;

	@Column(name = "recibe_mediciones", nullable = false)
	private boolean recibeMediciones;

	@Column(name = "recibe_informes", nullable = false)
	private boolean recibeInformes;

	@Column(name = "recibe_alertas", nullable = false)
	private boolean recibeAlertas;

	@Column(name = "correo_habilitado", nullable = false)
	private boolean correoHabilitado;

	@Column(name = "whatsapp_habilitado", nullable = false)
	private boolean whatsappHabilitado;

	public DestinatarioInforme(Usuario usuario, DestinatarioRequest request) {
		this.usuario = usuario;
		actualizar(request);
	}

	public void actualizar(DestinatarioRequest request) {
		nombre = request.nombre().strip();
		correo = limpiar(request.correo());
		whatsapp = limpiar(request.whatsapp());
		recibeMediciones = request.recibeMediciones();
		recibeInformes = request.recibeInformes();
		recibeAlertas = request.recibeAlertas();
		correoHabilitado = request.correoHabilitado();
		whatsappHabilitado = request.whatsappHabilitado();
	}

	private static String limpiar(String value) { return value == null || value.isBlank() ? null : value.strip(); }
}
