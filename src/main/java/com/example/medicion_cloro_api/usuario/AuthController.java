package com.example.medicion_cloro_api.usuario;

import jakarta.validation.Valid;
import com.example.medicion_cloro_api.granja.GranjaResponse;
import java.util.List;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.access.prepost.PreAuthorize;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

	private final AuthService authService;

	@GetMapping("/granjas")
	public List<GranjaResponse> granjasDisponibles(@org.springframework.security.core.annotation.AuthenticationPrincipal String correo) {
		return authService.granjasDisponibles(correo);
	}

	@PostMapping("/registro")
	@PreAuthorize("hasAnyRole('JEFATURA', 'ADMINISTRADOR', 'ADMINISTRADOR_PLATAFORMA')")
	public ResponseEntity<AuthResponse> registrar(@Valid @RequestBody RegistroRequest request,
			@org.springframework.security.core.annotation.AuthenticationPrincipal String correo) {
		return ResponseEntity.status(HttpStatus.CREATED).body(authService.registrarEnEmpresa(request, correo));
	}

	@PostMapping("/login")
	@Operation(security = {})
	public AuthResponse iniciarSesion(@Valid @RequestBody LoginRequest request) {
		return authService.iniciarSesion(request);
	}

	@PostMapping("/recuperar-clave")
	@Operation(security = {})
	public ResponseEntity<Void> recuperarClave(@Valid @RequestBody RecuperarClaveRequest request) {
		authService.recuperarClave(request);
		return ResponseEntity.noContent().build();
	}
}
