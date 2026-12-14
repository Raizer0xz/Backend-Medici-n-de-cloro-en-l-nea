package com.example.medicion_cloro_api.punto;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/puntos")
@RequiredArgsConstructor
public class PuntoController {

	private final PuntoService puntoService;

	@GetMapping
	public List<PuntoResponse> listar(@AuthenticationPrincipal String correo) {
		return puntoService.listar(correo);
	}

	@GetMapping("/{id}")
	public PuntoResponse obtener(@PathVariable Long id, @AuthenticationPrincipal String correo) {
		return puntoService.obtener(id, correo);
	}

	@PostMapping
	@PreAuthorize("hasAnyRole('JEFATURA', 'ADMINISTRADOR', 'ADMINISTRADOR_PLATAFORMA')")
	public ResponseEntity<PuntoResponse> crear(
			@Valid @RequestBody PuntoRequest request,
			@AuthenticationPrincipal String correo) {
		PuntoResponse creado = puntoService.crear(request, correo);
		return ResponseEntity.created(URI.create("/api/v1/puntos/" + creado.id())).body(creado);
	}

	@PutMapping("/{id}")
	@PreAuthorize("hasAnyRole('JEFATURA', 'ADMINISTRADOR', 'ADMINISTRADOR_PLATAFORMA')")
	public PuntoResponse actualizar(
			@PathVariable Long id,
			@Valid @RequestBody PuntoRequest request,
			@AuthenticationPrincipal String correo) {
		return puntoService.actualizar(id, request, correo);
	}

	@DeleteMapping("/{id}")
	@PreAuthorize("hasAnyRole('JEFATURA', 'ADMINISTRADOR', 'ADMINISTRADOR_PLATAFORMA')")
	public ResponseEntity<Void> eliminar(@PathVariable Long id, @AuthenticationPrincipal String correo) {
		puntoService.eliminar(id, correo);
		return ResponseEntity.noContent().build();
	}
}
