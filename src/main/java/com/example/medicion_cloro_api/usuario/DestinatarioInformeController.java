package com.example.medicion_cloro_api.usuario;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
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
@RequestMapping("/api/v1/usuarios/perfil/destinatarios")
@RequiredArgsConstructor
public class DestinatarioInformeController {

	private final DestinatarioInformeService service;

	@GetMapping
	public List<DestinatarioResponse> listar(@AuthenticationPrincipal String correo) {
		return service.listar(correo);
	}

	@PostMapping
	public ResponseEntity<DestinatarioResponse> crear(@AuthenticationPrincipal String correo,
			@Valid @RequestBody DestinatarioRequest request) {
		DestinatarioResponse creado = service.crear(correo, request);
		return ResponseEntity.created(URI.create("/api/v1/usuarios/perfil/destinatarios/" + creado.id())).body(creado);
	}

	@PutMapping("/{id}")
	public DestinatarioResponse actualizar(@AuthenticationPrincipal String correo, @PathVariable long id,
			@Valid @RequestBody DestinatarioRequest request) {
		return service.actualizar(correo, id, request);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> eliminar(@AuthenticationPrincipal String correo, @PathVariable long id) {
		service.eliminar(correo, id);
		return ResponseEntity.noContent().build();
	}
}
