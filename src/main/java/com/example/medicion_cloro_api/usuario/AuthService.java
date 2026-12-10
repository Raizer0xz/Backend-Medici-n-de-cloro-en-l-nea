package com.example.medicion_cloro_api.usuario;

import com.example.medicion_cloro_api.common.ConflictException;
import com.example.medicion_cloro_api.common.ResourceNotFoundException;
import com.example.medicion_cloro_api.granja.Granja;
import com.example.medicion_cloro_api.granja.GranjaRepository;
import com.example.medicion_cloro_api.granja.GranjaResponse;
import java.util.HashSet;
import java.util.List;
import java.util.Base64;
import java.security.SecureRandom;
import java.nio.charset.StandardCharsets;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthService {

	private static final SecureRandom RANDOM = new SecureRandom();
	private final UsuarioRepository usuarioRepository;
	private final GranjaRepository granjaRepository;
	private final PasswordEncoder passwordEncoder;
	private final JwtService jwtService;

	@Transactional(readOnly = true)
	public List<GranjaResponse> granjasDisponibles() {
		return granjaRepository.findAll().stream().map(GranjaResponse::desde).toList();
	}

	public AuthResponse registrar(RegistroRequest request) {
		if (request.rol() != RolUsuario.OPERARIO && request.rol() != RolUsuario.AUDITOR) {
			throw new RolRegistroNoPermitidoException();
		}
		String correo = request.correo().trim().toLowerCase(java.util.Locale.ROOT);
		if (usuarioRepository.existsByCorreoIgnoreCase(correo)) {
			throw new ConflictException("Ya existe una cuenta con ese correo.");
		}
		var granjas = new HashSet<>(granjaRepository.findAllById(request.granjasIds()));
		if (granjas.size() != request.granjasIds().size()) {
			throw new ResourceNotFoundException("Una o más granjas seleccionadas no existen.");
		}

		Usuario usuario = new Usuario();
		usuario.setNombre(request.nombre().trim());
		usuario.setCorreo(correo);
		usuario.setDireccion(request.direccion().trim());
		usuario.setClaveHash(passwordEncoder.encode(request.clave()));
		usuario.setRol(request.rol());
		usuario.asignarGranjas(granjas);
		return respuesta(usuarioRepository.save(usuario));
	}

	@Transactional(readOnly = true)
	public AuthResponse iniciarSesion(LoginRequest request) {
		Usuario usuario = usuarioRepository.findByCorreoIgnoreCase(request.correo().trim())
				.filter(found -> passwordEncoder.matches(request.clave(), found.getClaveHash()))
				.orElseThrow(InvalidCredentialsException::new);
		return respuesta(usuario);
	}

	private AuthResponse respuesta(Usuario usuario) {
		return new AuthResponse(jwtService.crearToken(usuario), "Bearer", jwtService.expiraEnSegundos(),
				UsuarioResponse.desde(usuario));
	}

	@Transactional(readOnly = true)
	public UsuarioResponse obtenerPerfil(String correo) {
		return UsuarioResponse.desde(buscarCuenta(correo));
	}

	public UsuarioResponse actualizarPerfil(String correo, PerfilRequest request) {
		Usuario usuario = buscarCuenta(correo);
		usuario.setNombre(request.nombre().strip());
		usuario.setDireccion(request.direccion().strip());
		return UsuarioResponse.desde(usuario);
	}

	public String crearCodigoRecuperacion(String correo, String clave) {
		Usuario usuario = bloquearCuenta(correo);
		if (!passwordEncoder.matches(clave, usuario.getClaveHash())) {
			throw new InvalidCredentialsException();
		}
		byte[] aleatorio = new byte[24];
		RANDOM.nextBytes(aleatorio);
		String codigo = Base64.getUrlEncoder().withoutPadding().encodeToString(aleatorio);
		usuario.setCodigoRecuperacionHash(passwordEncoder.encode(codigo));
		return codigo;
	}

	public void recuperarClave(RecuperarClaveRequest request) {
		if (request.claveNueva().getBytes(StandardCharsets.UTF_8).length > 72) {
			throw new ConflictException("La contraseña supera el límite de 72 bytes.");
		}
		Usuario usuario = bloquearCuenta(request.correo());
		String hash = usuario.getCodigoRecuperacionHash();
		if (hash == null || !passwordEncoder.matches(request.codigo(), hash)) {
			throw new InvalidCredentialsException();
		}
		usuario.recuperarClave(passwordEncoder.encode(request.claveNueva()));
	}

	private Usuario bloquearCuenta(String correo) {
		return usuarioRepository.findLockedByCorreoIgnoreCase(correo.trim())
				.orElseThrow(InvalidCredentialsException::new);
	}

	private Usuario buscarCuenta(String correo) {
		return usuarioRepository.findByCorreoIgnoreCase(correo)
				.orElseThrow(() -> new ResourceNotFoundException("La cuenta no existe."));
	}
}
