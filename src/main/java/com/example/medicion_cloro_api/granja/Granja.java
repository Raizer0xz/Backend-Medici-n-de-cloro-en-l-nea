package com.example.medicion_cloro_api.granja;

import com.example.medicion_cloro_api.empresa.Empresa;
import jakarta.persistence.Column;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import java.util.HashSet;
import java.util.Set;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "granjas")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Granja {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, unique = true, length = 120)
	private String nombre;
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "empresa_id")
	private Empresa empresa;
	@Column(name = "logo_url", length = 500)
	private String logoUrl;
	@Column(length = 255)
	private String ubicacion;
	@Column(precision = 10, scale = 7)
	private java.math.BigDecimal latitud;
	@Column(precision = 10, scale = 7)
	private java.math.BigDecimal longitud;

	@ManyToMany(mappedBy = "granjas", fetch = jakarta.persistence.FetchType.LAZY)
	private Set<com.example.medicion_cloro_api.usuario.Usuario> usuarios = new HashSet<>();

	public Granja(String nombre) { this.nombre = nombre; }
	public Granja(String nombre, Empresa empresa) { this.nombre = nombre; this.empresa = empresa; }
	public void actualizar(String nombre, Empresa empresa, String logoUrl, String ubicacion,
			java.math.BigDecimal latitud, java.math.BigDecimal longitud) {
		this.nombre = nombre;
		this.empresa = empresa;
		this.logoUrl = logoUrl;
		this.ubicacion = ubicacion;
		this.latitud = latitud;
		this.longitud = longitud;
	}
}
