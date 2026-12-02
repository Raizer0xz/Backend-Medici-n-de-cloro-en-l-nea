package com.example.medicion_cloro_api.alerta;

import com.example.medicion_cloro_api.medicion.DireccionDesviacion;
import com.example.medicion_cloro_api.medicion.EstadoCloro;
import com.example.medicion_cloro_api.medicion.Medicion;
import com.example.medicion_cloro_api.punto.Punto;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "alertas")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Alerta {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "punto_id", nullable = false)
	private Punto punto;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "medicion_id", nullable = false)
	@Setter
	private Medicion medicion;

	@Column(nullable = false, precision = 8, scale = 3)
	@Setter
	private BigDecimal nivel;

	@Column(name = "fecha_hora", nullable = false)
	@Setter
	private LocalDateTime fechaHora;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	@Setter
	private EstadoCloro estado;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	@Setter
	private DireccionDesviacion direccion;

	@Column(nullable = false)
	@Setter
	private boolean atendida;

	@Column(name = "cerrada_por", length = 180)
	@Setter
	private String cerradaPor;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "medicion_verificada_id")
	@Setter
	private Medicion medicionVerificada;

	public Alerta(Punto punto, Medicion medicion) {
		this.punto = punto;
		actualizar(medicion);
	}

	public void actualizar(Medicion medicion) {
		this.medicion = medicion;
		this.nivel = medicion.getNivelCloroMgL();
		this.fechaHora = medicion.getFechaHora();
		this.estado = medicion.getEstado();
		this.direccion = medicion.getDireccion();
	}
}
