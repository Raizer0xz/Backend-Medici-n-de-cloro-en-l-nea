package com.example.medicion_cloro_api.punto;

import com.example.medicion_cloro_api.granja.Granja;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "puntos_medicion")
@Getter
@NoArgsConstructor(access = AccessLevel.PUBLIC)
public class Punto {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "granja_id", nullable = false)
	private Granja granja;

	@Column(nullable = false, length = 100)
	@Setter
	private String nombre;

	@Column(length = 150)
	@Setter
	private String ubicacion;

	@Column(nullable = false, length = 50)
	@Setter
	private String densidad;

	@Column(nullable = false, length = 30)
	@Setter
	private String codigo;

	@Column(nullable = false, length = 100)
	@Setter
	private String galpon;

	@Column(nullable = false, length = 50)
	@Setter
	private String tipo;

	@Column(name = "nivel_actual", nullable = false, precision = 8, scale = 3)
	@Setter
	private BigDecimal nivelActual = BigDecimal.ZERO;

	@Column(name = "actualizado_en", nullable = false)
	@Setter
	private LocalDateTime actualizadoEn = LocalDateTime.now();

	@Column(name = "critico_bajo", nullable = false, precision = 8, scale = 3)
	@Setter
	private BigDecimal criticoBajo = new BigDecimal("2.0");

	@Column(name = "normal_bajo", nullable = false, precision = 8, scale = 3)
	@Setter
	private BigDecimal normalBajo = new BigDecimal("3.0");

	@Column(name = "normal_alto", nullable = false, precision = 8, scale = 3)
	@Setter
	private BigDecimal normalAlto = new BigDecimal("5.0");

	@Column(name = "critico_alto", nullable = false, precision = 8, scale = 3)
	@Setter
	private BigDecimal criticoAlto = new BigDecimal("6.0");

	public Granja getGranja() {
		return granja;
	}

	public void setGranja(Granja granja) {
		this.granja = granja;
	}

	public void actualizar(
			Granja granja,
			String nombre,
			String ubicacion,
			String densidad,
			String codigo,
			String galpon,
			String tipo,
			BigDecimal criticoBajo,
			BigDecimal normalBajo,
			BigDecimal normalAlto,
			BigDecimal criticoAlto) {
		this.granja = granja;
		this.nombre = nombre;
		this.ubicacion = ubicacion;
		this.densidad = densidad;
		this.codigo = codigo;
		this.galpon = galpon;
		this.tipo = tipo;
		this.criticoBajo = criticoBajo;
		this.normalBajo = normalBajo;
		this.normalAlto = normalAlto;
		this.criticoAlto = criticoAlto;
	}
}
