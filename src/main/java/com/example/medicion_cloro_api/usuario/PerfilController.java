package com.example.medicion_cloro_api.usuario;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/usuarios/perfil")
@RequiredArgsConstructor
public class PerfilController {

	private final AuthService authService;

	@GetMapping
	public UsuarioResponse obtener(@AuthenticationPrincipal String correo) {
		return authService.obtenerPerfil(correo);
	}

	@PutMapping
	public UsuarioResponse actualizar(@AuthenticationPrincipal String correo,
			@Valid @RequestBody PerfilRequest request) {
		return authService.actualizarPerfil(correo, request);
	}

	@PostMapping("/codigo-recuperacion")
	public ResponseEntity<CodigoResponse> crearCodigo(@AuthenticationPrincipal String correo,
			@Valid @RequestBody ClaveActualRequest request) {
		return ResponseEntity.ok().cacheControl(CacheControl.noStore())
				.body(new CodigoResponse(authService.crearCodigoRecuperacion(correo, request.clave())));
	}

	public record ClaveActualRequest(@NotBlank @Size(max = 72) String clave) {}

	public record CodigoResponse(String codigo) {}
}
