package com.example.medicion_cloro_api.empresa;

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
@RequestMapping("/api/v1/empresas")
@RequiredArgsConstructor
public class EmpresaController {
	private final EmpresaService empresaService;
	@GetMapping public List<EmpresaResponse> listar(@AuthenticationPrincipal String correo) { return empresaService.listar(correo); }
	@PostMapping @PreAuthorize("hasAnyRole('JEFATURA', 'ADMINISTRADOR_PLATAFORMA')")
	public ResponseEntity<EmpresaResponse> crear(@Valid @RequestBody EmpresaRequest request, @AuthenticationPrincipal String correo) {
		EmpresaResponse created = empresaService.crear(request, correo);
		return ResponseEntity.created(URI.create("/api/v1/empresas/" + created.id())).body(created);
	}
	@PutMapping("/{id}") @PreAuthorize("hasAnyRole('JEFATURA', 'ADMINISTRADOR', 'ADMINISTRADOR_PLATAFORMA')")
	public EmpresaResponse actualizar(@PathVariable Long id, @Valid @RequestBody EmpresaRequest request, @AuthenticationPrincipal String correo) {
		return empresaService.actualizar(id, request, correo);
	}
}
