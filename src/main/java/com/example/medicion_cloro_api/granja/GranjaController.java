package com.example.medicion_cloro_api.granja;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/granjas")
@RequiredArgsConstructor
public class GranjaController {
	private final GranjaService granjaService;
	@GetMapping public List<GranjaResponse> listar(@AuthenticationPrincipal String correo) { return granjaService.listar(correo); }
	@PostMapping @PreAuthorize("hasAnyRole('JEFATURA', 'ADMINISTRADOR', 'ADMINISTRADOR_PLATAFORMA')")
	public ResponseEntity<GranjaResponse> crear(@Valid @RequestBody GranjaRequest request, @AuthenticationPrincipal String correo) {
		GranjaResponse created = granjaService.crear(request, correo);
		return ResponseEntity.created(URI.create("/api/v1/granjas/" + created.id())).body(created);
	}
	@PutMapping("/{id}") @PreAuthorize("hasAnyRole('JEFATURA', 'ADMINISTRADOR', 'ADMINISTRADOR_PLATAFORMA')")
	public GranjaResponse actualizar(@PathVariable Long id, @Valid @RequestBody GranjaRequest request, @AuthenticationPrincipal String correo) {
		return granjaService.actualizar(id, request, correo);
	}
}
