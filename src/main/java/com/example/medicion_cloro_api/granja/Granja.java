package com.example.medicion_cloro_api.granja;

import jakarta.persistence.Column;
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

	@ManyToMany(mappedBy = "granjas", fetch = jakarta.persistence.FetchType.LAZY)
	private Set<com.example.medicion_cloro_api.usuario.Usuario> usuarios = new HashSet<>();

	public Granja(String nombre) {
		this.nombre = nombre;
	}
}
