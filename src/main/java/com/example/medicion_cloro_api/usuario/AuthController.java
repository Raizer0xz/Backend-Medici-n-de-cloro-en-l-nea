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

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

	private final AuthService authService;

	@GetMapping("/granjas")
	@Operation(security = {})
	public List<GranjaResponse> granjasDisponibles() {
		return authService.granjasDisponibles();
	}

	@PostMapping("/registro")
	@Operation(security = {})
	public ResponseEntity<AuthResponse> registrar(@Valid @RequestBody RegistroRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(authService.registrar(request));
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
