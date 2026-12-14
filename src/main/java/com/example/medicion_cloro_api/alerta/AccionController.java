package com.example.medicion_cloro_api.alerta;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/alertas/{alertaId}/acciones")
@RequiredArgsConstructor
public class AccionController {

	private final AccionService accionService;

	@GetMapping
	public List<AccionResponse> listar(
			@PathVariable Long alertaId,
			@AuthenticationPrincipal String correo) {
		return accionService.listar(alertaId, correo);
	}

	@PostMapping
	@PreAuthorize("hasAnyRole('SUPERVISOR', 'JEFATURA', 'ADMINISTRADOR', 'ADMINISTRADOR_PLATAFORMA')")
	public ResponseEntity<AccionResponse> crear(
			@PathVariable Long alertaId,
			@Valid @RequestBody AccionRequest request,
			@AuthenticationPrincipal String correo) {
		AccionResponse creada = accionService.crear(alertaId, request, correo);
		return ResponseEntity.created(URI.create("/api/v1/alertas/" + alertaId + "/acciones/" + creada.id()))
				.body(creada);
	}
}
