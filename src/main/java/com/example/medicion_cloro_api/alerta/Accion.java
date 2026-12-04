package com.example.medicion_cloro_api.alerta;

import com.example.medicion_cloro_api.medicion.Medicion;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "acciones_correctivas")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Accion {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "alerta_id", nullable = false)
	private Alerta alerta;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "medicion_id", nullable = false)
	private Medicion medicion;

	@Column(nullable = false, length = 1000)
	private String descripcion;

	@Column(nullable = false, length = 120)
	private String responsable;

	@Column(name = "fecha_hora", nullable = false)
	private LocalDateTime fechaHora;

	@Column(nullable = false, length = 20)
	@Setter
	private String estado = "ABIERTA";

	@Column(name = "client_request_id", unique = true, length = 100)
	private String clientRequestId;

	public Accion(
			Alerta alerta,
			Medicion medicion,
			String descripcion,
			String responsable,
			String clientRequestId) {
		this.alerta = alerta;
		this.medicion = medicion;
		this.descripcion = descripcion;
		this.responsable = responsable;
		this.fechaHora = LocalDateTime.now();
		this.clientRequestId = clientRequestId;
	}
}
