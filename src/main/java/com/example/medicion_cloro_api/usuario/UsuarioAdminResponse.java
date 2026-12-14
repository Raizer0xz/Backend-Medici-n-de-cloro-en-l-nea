package com.example.medicion_cloro_api.usuario;

import com.example.medicion_cloro_api.granja.GranjaResponse;
import java.util.List;

public record UsuarioAdminResponse(Long id, String nombre, String correo, String direccion,
		RolUsuario rol, List<GranjaResponse> granjas) {
	public static UsuarioAdminResponse desde(Usuario usuario, Long empresaId) {
		return new UsuarioAdminResponse(usuario.getId(), usuario.getNombre(), usuario.getCorreo(),
			usuario.getDireccion(), usuario.getRol(), usuario.getGranjas().stream()
				.filter(granja -> granja.getEmpresa() != null && granja.getEmpresa().getId().equals(empresaId))
				.map(GranjaResponse::desde).toList());
	}
}
