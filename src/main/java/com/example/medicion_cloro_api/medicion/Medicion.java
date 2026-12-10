package com.example.medicion_cloro_api.medicion;

import com.example.medicion_cloro_api.punto.Punto;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "mediciones", uniqueConstraints = @UniqueConstraint(
		name = "uk_medicion_solicitud", columnNames = {"punto_id", "registrada_por", "solicitud_id"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Medicion {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "punto_id", nullable = false)
	@Setter
	private Punto punto;

	@Column(name = "nivel_cloro_mg_l", nullable = false, precision = 8, scale = 3)
	@Setter
	private BigDecimal nivelCloroMgL;

	@Column(name = "fecha_hora", nullable = false)
	@Setter
	private LocalDateTime fechaHora;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	@Setter
	private EstadoCloro estado;

	@Enumerated(EnumType.STRING)
	@Column(length = 20)
	@Setter
	private DireccionDesviacion direccion;

	@Column(name = "registrada_por", nullable = false, length = 180)
	@Setter
	private String registradaPor;

	@Column(name = "solicitud_id", length = 36, updatable = false)
	@Setter
	private String solicitudId;

	public void actualizar(Punto punto, BigDecimal nivelCloroMgL, LocalDateTime fechaHora) {
		this.punto = punto;
		this.nivelCloroMgL = nivelCloroMgL;
		this.fechaHora = fechaHora;
	}
}
