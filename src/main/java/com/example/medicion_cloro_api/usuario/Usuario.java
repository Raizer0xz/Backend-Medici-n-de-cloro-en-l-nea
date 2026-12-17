package com.example.medicion_cloro_api.usuario;

import com.example.medicion_cloro_api.granja.Granja;
import com.example.medicion_cloro_api.empresa.Empresa;
import com.example.medicion_cloro_api.empresa.Empresa;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import java.util.HashSet;
import java.util.Set;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "usuarios")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Usuario {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, length = 120)
	@Setter
	private String nombre;

	@Column(nullable = false, unique = true, length = 180)
	@Setter
	private String correo;

	@Column(nullable = false, length = 180)
	@Setter
	private String direccion;

	@Column(length = 30)
	@Setter
	private String telefono;

	@Lob
	@Column(name = "foto_perfil", columnDefinition = "LONGBLOB")
	private byte[] fotoPerfil;

	@Column(name = "foto_perfil_tipo", length = 80)
	private String fotoPerfilTipo;

	public byte[] fotoPerfil() { return fotoPerfil == null ? null : fotoPerfil.clone(); }
	public String fotoPerfilTipo() { return fotoPerfilTipo; }
	public boolean tieneFotoPerfil() { return fotoPerfil != null && fotoPerfil.length > 0; }
	public void actualizarFotoPerfil(byte[] contenido, String tipo) {
		fotoPerfil = contenido == null ? null : contenido.clone();
		fotoPerfilTipo = contenido == null ? null : tipo;
	}

	@Column(nullable = false, length = 100)
	@Setter
	private String claveHash;

	@Column(length = 100)
	@Setter
	private String codigoRecuperacionHash;

	@Column
	private Long versionCredenciales;

	public long versionCredenciales() {
		return versionCredenciales == null ? 0L : versionCredenciales;
	}

	public void recuperarClave(String nuevaClaveHash) {
		claveHash = nuevaClaveHash;
		codigoRecuperacionHash = null;
		versionCredenciales = versionCredenciales() + 1;
	}

	public void actualizarCredenciales(String nuevoCorreo, String nuevaClaveHash) {
		if (nuevoCorreo != null) correo = nuevoCorreo;
		if (nuevaClaveHash != null) claveHash = nuevaClaveHash;
		codigoRecuperacionHash = null;
		versionCredenciales = versionCredenciales() + 1;
	}

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 30)
	@Setter
	private RolUsuario rol;

	@ManyToMany(fetch = FetchType.LAZY)
	@JoinTable(
			name = "usuario_granjas",
			joinColumns = @JoinColumn(name = "usuario_id"),
			inverseJoinColumns = @JoinColumn(name = "granja_id"))
	private Set<Granja> granjas = new HashSet<>();

	@ManyToMany(fetch = FetchType.LAZY)
	@JoinTable(name = "usuario_empresas", joinColumns = @JoinColumn(name = "usuario_id"),
			inverseJoinColumns = @JoinColumn(name = "empresa_id"))
	private Set<Empresa> empresas = new HashSet<>();

	public void asignarGranjas(Set<Granja> granjas) {
		this.granjas.clear();
		this.granjas.addAll(granjas);
	}
	public void reemplazarEmpresas(Set<Empresa> empresas) {
		this.empresas.clear();
		this.empresas.addAll(empresas);
	}

	public void agregarGranja(Granja granja) { this.granjas.add(granja); }
	public void agregarEmpresa(Empresa empresa) { this.empresas.add(empresa); }
	public boolean esAdministradorPlataforma() { return rol == RolUsuario.ADMINISTRADOR_PLATAFORMA; }
	public boolean administra(Empresa empresa) { return esAdministradorPlataforma() || empresas.contains(empresa); }
}
