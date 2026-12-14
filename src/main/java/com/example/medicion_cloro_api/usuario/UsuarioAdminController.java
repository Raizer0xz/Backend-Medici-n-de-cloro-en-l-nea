package com.example.medicion_cloro_api.usuario;

import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/usuarios")
@RequiredArgsConstructor
public class UsuarioAdminController {
	private final UsuarioAdminService service;

	@GetMapping
	@PreAuthorize("hasAnyRole('JEFATURA', 'ADMINISTRADOR', 'ADMINISTRADOR_PLATAFORMA')")
	public List<UsuarioAdminResponse> listar(@RequestParam Long empresaId, @AuthenticationPrincipal String correo) {
		return service.listar(empresaId, correo);
	}

	@PutMapping("/{id}/granjas")
	@PreAuthorize("hasAnyRole('JEFATURA', 'ADMINISTRADOR', 'ADMINISTRADOR_PLATAFORMA')")
	public UsuarioAdminResponse asignarGranjas(@PathVariable Long id, @Valid @RequestBody ActualizarGranjasRequest request,
			@AuthenticationPrincipal String correo) {
		return service.actualizarGranjas(id, request, correo);
	}

	@PutMapping("/{id}/rol")
	@PreAuthorize("hasAnyRole('JEFATURA', 'ADMINISTRADOR', 'ADMINISTRADOR_PLATAFORMA')")
	public UsuarioAdminResponse asignarRol(@PathVariable Long id, @Valid @RequestBody ActualizarRolRequest request,
			@AuthenticationPrincipal String correo) {
		return service.actualizarRol(id, request, correo);
	}
}
