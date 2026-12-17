package com.example.medicion_cloro_api.medicion;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/mediciones")
@RequiredArgsConstructor
public class MedicionController {

	private final MedicionService medicionService;
	private final MedicionRevisionService revisionService;

	@GetMapping
	public List<MedicionResponse> listar(
			@RequestParam(required = false) Long puntoId,
			@AuthenticationPrincipal String correo) {
		return medicionService.listar(puntoId, correo);
	}

	@GetMapping("/{id}")
	public MedicionResponse obtener(@PathVariable Long id, @AuthenticationPrincipal String correo) {
		return medicionService.obtener(id, correo);
	}

	@GetMapping("/{id}/revisiones")
	public List<MedicionRevisionResponse> revisiones(@PathVariable Long id, @AuthenticationPrincipal String correo) {
		return revisionService.listar(id, correo);
	}

	@PostMapping
	@PreAuthorize("hasAnyRole('OPERARIO', 'SUPERVISOR', 'JEFATURA', 'ADMINISTRADOR', 'ADMINISTRADOR_PLATAFORMA')")
	public ResponseEntity<MedicionResponse> crear(
			@Valid @RequestBody MedicionRequest request,
			@RequestHeader(name = "Idempotency-Key", required = false) UUID solicitud,
			@AuthenticationPrincipal String correo) {
		MedicionResponse creada = medicionService.crear(request, correo, solicitud);
		return ResponseEntity.created(URI.create("/api/v1/mediciones/" + creada.id())).body(creada);
	}

	@PutMapping("/{id}")
	@PreAuthorize("hasAnyRole('OPERARIO', 'SUPERVISOR', 'JEFATURA', 'ADMINISTRADOR', 'ADMINISTRADOR_PLATAFORMA')")
	public MedicionResponse actualizar(
			@PathVariable Long id,
			@Valid @RequestBody MedicionRequest request,
			@AuthenticationPrincipal String correo) {
		return medicionService.actualizar(id, request, correo);
	}

	@DeleteMapping("/{id}")
	@PreAuthorize("hasAnyRole('JEFATURA', 'ADMINISTRADOR', 'ADMINISTRADOR_PLATAFORMA')")
	public ResponseEntity<Void> eliminar(@PathVariable Long id, @AuthenticationPrincipal String correo) {
		medicionService.eliminar(id, correo);
		return ResponseEntity.noContent().build();
	}
}
