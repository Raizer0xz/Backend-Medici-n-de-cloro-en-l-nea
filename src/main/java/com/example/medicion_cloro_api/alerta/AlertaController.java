package com.example.medicion_cloro_api.alerta;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/alertas")
@RequiredArgsConstructor
public class AlertaController {

	private final AlertaService alertaService;

	@GetMapping
	public List<AlertaResponse> listar(@AuthenticationPrincipal String correo) {
		return alertaService.listar(correo);
	}

	@GetMapping("/{id}")
	public AlertaResponse obtener(@PathVariable Long id, @AuthenticationPrincipal String correo) {
		return alertaService.obtener(id, correo);
	}

	@PutMapping("/{id}/cerrar")
	@PreAuthorize("hasAnyRole('SUPERVISOR', 'JEFATURA', 'ADMINISTRADOR', 'ADMINISTRADOR_PLATAFORMA')")
	public AlertaResponse cerrar(@PathVariable Long id, @AuthenticationPrincipal String correo) {
		return alertaService.cerrar(id, correo);
	}
}
