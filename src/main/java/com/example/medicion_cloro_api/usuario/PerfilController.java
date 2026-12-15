package com.example.medicion_cloro_api.usuario;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.io.IOException;
import org.springframework.http.MediaType;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.bind.annotation.DeleteMapping;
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

	@PutMapping("/credenciales")
	public AuthResponse actualizarCredenciales(@AuthenticationPrincipal String correo,
			@Valid @RequestBody CambiarCredencialesRequest request) {
		return authService.actualizarCredenciales(correo, request);
	}

	@PutMapping(value = "/foto", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<Void> actualizarFoto(@AuthenticationPrincipal String correo,
			@RequestPart("archivo") MultipartFile archivo) throws IOException {
		if (archivo.isEmpty() || archivo.getSize() > 3 * 1024 * 1024) {
			throw new IllegalArgumentException("La foto debe pesar entre 1 byte y 3 MB.");
		}
		byte[] bytes = archivo.getBytes();
		String tipo = tipoImagenVerificada(bytes);
		authService.actualizarFotoPerfil(correo, bytes, tipo);
		return ResponseEntity.noContent().cacheControl(CacheControl.noStore()).build();
	}

	@GetMapping(value = "/foto")
	public ResponseEntity<byte[]> obtenerFoto(@AuthenticationPrincipal String correo) {
		AuthService.PerfilFoto foto = authService.obtenerFotoPerfil(correo);
		return ResponseEntity.ok().cacheControl(CacheControl.noStore())
				.header("X-Content-Type-Options", "nosniff")
				.contentType(MediaType.parseMediaType(foto.tipo())).body(foto.contenido());
	}

	@DeleteMapping("/foto")
	public ResponseEntity<Void> eliminarFoto(@AuthenticationPrincipal String correo) {
		authService.eliminarFotoPerfil(correo);
		return ResponseEntity.noContent().cacheControl(CacheControl.noStore()).build();
	}

	private static String tipoImagenVerificada(byte[] bytes) {
		if (bytes.length >= 8 && (bytes[0] & 255) == 0x89 && bytes[1] == 'P' && bytes[2] == 'N' && bytes[3] == 'G'
				&& bytes[4] == 13 && bytes[5] == 10 && bytes[6] == 26 && bytes[7] == 10) return "image/png";
		if (bytes.length >= 3 && (bytes[0] & 255) == 0xff && (bytes[1] & 255) == 0xd8 && (bytes[2] & 255) == 0xff) return "image/jpeg";
		if (bytes.length >= 12 && new String(bytes, 0, 4, java.nio.charset.StandardCharsets.US_ASCII).equals("RIFF")
				&& new String(bytes, 8, 4, java.nio.charset.StandardCharsets.US_ASCII).equals("WEBP")) return "image/webp";
		throw new IllegalArgumentException("Usa una fotografía PNG, JPEG o WebP válida.");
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
