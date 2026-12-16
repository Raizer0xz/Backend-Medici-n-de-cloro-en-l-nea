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
import jakarta.persistence.PrePersist;
import jakarta.persistence.Version;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.math.BigDecimal;
import java.math.RoundingMode;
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

	@Column(name = "temperatura_agua_c", precision = 5, scale = 2)
	@Setter private BigDecimal temperaturaAguaC;
	@Column(name = "temperatura_ambiente_c", precision = 5, scale = 2)
	@Setter private BigDecimal temperaturaAmbienteC;
	@Column(name = "humedad_porcentaje", precision = 5, scale = 2)
	@Setter private BigDecimal humedadPorcentaje;
	@Column(precision = 10, scale = 7)
	@Setter private BigDecimal latitud;
	@Column(precision = 10, scale = 7)
	@Setter private BigDecimal longitud;
	@Column(name = "precision_gps_metros", precision = 10, scale = 2)
	@Setter private BigDecimal precisionGpsMetros;
	@Column(length = 120)
	@Setter private String instrumento;
	@Column(length = 120)
	@Setter private String metodo;
	@Column(length = 1000)
	@Setter private String observaciones;
	@Column(name = "tipo_cloro", length = 30)
	@Setter private String tipoCloro;
	@Column(name = "recibida_en", nullable = false, updatable = false)
	private LocalDateTime recibidaEn;
	@Version
	@Column(nullable = false)
	private Long version = 0L;

	@PrePersist
	void registrarRecepcion() {
		if (recibidaEn == null) recibidaEn = LocalDateTime.now(java.time.ZoneOffset.UTC);
	}

	public void aplicarDatosTerreno(MedicionRequest request) {
		temperaturaAguaC = request.temperaturaAguaC();
		temperaturaAmbienteC = request.temperaturaAmbienteC();
		humedadPorcentaje = request.humedadPorcentaje();
		latitud = decimal(request.latitud(), 7);
		longitud = decimal(request.longitud(), 7);
		precisionGpsMetros = decimal(request.precisionGpsMetros(), 2);
		instrumento = limpiar(request.instrumento());
		metodo = limpiar(request.metodo());
		observaciones = limpiar(request.observaciones());
		tipoCloro = limpiar(request.tipoCloro());
	}

	public boolean coincideSolicitud(MedicionRequest request) {
		return igual(nivelCloroMgL, request.nivelCloroMgL())
				&& (request.fechaHora() == null || request.fechaHora().equals(fechaHora))
				&& igual(temperaturaAguaC, request.temperaturaAguaC())
				&& igual(temperaturaAmbienteC, request.temperaturaAmbienteC())
				&& igual(humedadPorcentaje, request.humedadPorcentaje())
				&& igual(latitud, decimal(request.latitud(), 7))
				&& igual(longitud, decimal(request.longitud(), 7))
				&& igual(precisionGpsMetros, decimal(request.precisionGpsMetros(), 2))
				&& igual(instrumento, limpiar(request.instrumento()))
				&& igual(metodo, limpiar(request.metodo()))
				&& igual(observaciones, limpiar(request.observaciones()))
				&& igual(tipoCloro, limpiar(request.tipoCloro()));
	}

	// Usar la misma escala de las columnas DECIMAL al guardar y al comparar un reintento.
	private static BigDecimal decimal(Double value, int escala) {
		return value == null ? null : BigDecimal.valueOf(value).setScale(escala, RoundingMode.HALF_UP);
	}
	private static String limpiar(String value) { return value == null || value.isBlank() ? null : value.trim(); }
	private static boolean igual(BigDecimal first, BigDecimal second) {
		return first == null ? second == null : second != null && first.compareTo(second) == 0;
	}
	private static boolean igual(Object first, Object second) { return java.util.Objects.equals(first, second); }

	public void actualizar(Punto punto, BigDecimal nivelCloroMgL, LocalDateTime fechaHora) {
		this.punto = punto;
		this.nivelCloroMgL = nivelCloroMgL;
		this.fechaHora = fechaHora;
	}
}
