package com.example.medicion_cloro_api.usuario;

import java.util.List;

public record UsuarioResponse(
		Long id,
		String nombre,
		String correo,
		String direccion,
		String telefono,
		boolean fotoPerfilDisponible,
		RolUsuario rol,
		List<Long> granjasIds) {

	public static UsuarioResponse desde(Usuario usuario) {
		return new UsuarioResponse(
				usuario.getId(),
				usuario.getNombre(),
				usuario.getCorreo(),
				usuario.getDireccion(),
				usuario.getTelefono(),
				usuario.tieneFotoPerfil(),
				usuario.getRol(),
				usuario.getGranjas().stream().map(granja -> granja.getId()).sorted().toList());
	}
}
