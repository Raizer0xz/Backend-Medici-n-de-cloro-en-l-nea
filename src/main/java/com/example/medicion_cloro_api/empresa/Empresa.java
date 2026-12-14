package com.example.medicion_cloro_api.empresa;

import com.example.medicion_cloro_api.granja.Granja;
import com.example.medicion_cloro_api.usuario.Usuario;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "empresas")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Empresa {
	@Id @GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@Column(nullable = false, length = 120)
	private String nombre;
	@Column(name = "logo_url", length = 500)
	private String logoUrl;
	@Column(length = 255)
	private String ubicacion;
	@Column(precision = 10, scale = 7)
	private BigDecimal latitud;
	@Column(precision = 10, scale = 7)
	private BigDecimal longitud;
	@Column(nullable = false)
	private boolean activa = true;
	@OneToMany(mappedBy = "empresa", fetch = FetchType.LAZY)
	private Set<Granja> granjas = new HashSet<>();
	@ManyToMany(mappedBy = "empresas", fetch = FetchType.LAZY)
	private Set<Usuario> administradores = new HashSet<>();

	public Empresa(String nombre) { this.nombre = nombre; }
	public void actualizar(String nombre, String logoUrl, String ubicacion, BigDecimal latitud, BigDecimal longitud) {
		this.nombre = nombre;
		this.logoUrl = logoUrl;
		this.ubicacion = ubicacion;
		this.latitud = latitud;
		this.longitud = longitud;
	}
}