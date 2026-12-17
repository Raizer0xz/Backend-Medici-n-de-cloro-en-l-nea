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
	public List<GranjaResponse> granjasDisponibles(String correo) {
		return usuarioRepository.findByCorreoIgnoreCase(correo)
			.map(usuario -> (usuario.esAdministradorPlataforma() ? granjaRepository.findAll() : usuario.getGranjas()).stream().map(GranjaResponse::desde).toList())
			.orElseGet(List::of);
	}

	public AuthResponse registrarEnEmpresa(RegistroRequest request, String correoActor) {
		Usuario actor = usuarioRepository.findByCorreoIgnoreCase(correoActor)
			.orElseThrow(InvalidCredentialsException::new);
		if (actor.getRol() != RolUsuario.JEFATURA && actor.getRol() != RolUsuario.ADMINISTRADOR && !actor.esAdministradorPlataforma()) throw new org.springframework.security.access.AccessDeniedException("Only authorized administration can create accounts.");
		String correo = request.correo().trim().toLowerCase(java.util.Locale.ROOT);
		if (usuarioRepository.existsByCorreoIgnoreCase(correo)) throw new ConflictException("An account already exists with that email.");
		var granjas = new HashSet<>(granjaRepository.findAllById(request.granjasIds()));
		if (granjas.isEmpty() || granjas.size() != request.granjasIds().size()
				|| granjas.stream().anyMatch(granja -> granja.getEmpresa() == null || !actor.administra(granja.getEmpresa()))) {
			throw new org.springframework.security.access.AccessDeniedException("You can only assign farms from a company you administer.");
		}
		if (request.rol() == RolUsuario.JEFATURA || request.rol() == RolUsuario.ADMINISTRADOR_PLATAFORMA) throw new org.springframework.security.access.AccessDeniedException("Platform administration cannot be granted through the user registration endpoint.");
		if (actor.getRol() != RolUsuario.ADMINISTRADOR_PLATAFORMA && request.rol() == RolUsuario.ADMINISTRADOR) throw new org.springframework.security.access.AccessDeniedException("Solo el administrador principal puede crear administradores de empresa.");
		Usuario created = new Usuario();
		created.setNombre(request.nombre().trim());
		created.setCorreo(correo);
		created.setDireccion(request.direccion().trim());
		created.setClaveHash(passwordEncoder.encode(request.clave()));
		created.setRol(request.rol());
		created.asignarGranjas(granjas);
		granjas.stream().map(com.example.medicion_cloro_api.granja.Granja::getEmpresa).distinct().forEach(created::agregarEmpresa);
		return respuesta(usuarioRepository.save(created));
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
		usuario.setTelefono(request.telefono() == null || request.telefono().isBlank() ? null : request.telefono().strip());
		return UsuarioResponse.desde(usuario);
	}

	public void actualizarFotoPerfil(String correo, byte[] contenido, String tipo) {
		buscarCuenta(correo).actualizarFotoPerfil(contenido, tipo);
	}

	@Transactional(readOnly = true)
	public PerfilFoto obtenerFotoPerfil(String correo) {
		Usuario usuario = buscarCuenta(correo);
		if (!usuario.tieneFotoPerfil()) throw new ResourceNotFoundException("El perfil no tiene una fotografía.");
		return new PerfilFoto(usuario.fotoPerfil(), usuario.fotoPerfilTipo());
	}

	public void eliminarFotoPerfil(String correo) {
		buscarCuenta(correo).actualizarFotoPerfil(null, null);
	}

	public record PerfilFoto(byte[] contenido, String tipo) {}

	public AuthResponse actualizarCredenciales(String correoAutenticado, CambiarCredencialesRequest request) {
		Usuario usuario = bloquearCuenta(correoAutenticado);
		if (!passwordEncoder.matches(request.claveActual(), usuario.getClaveHash())) {
			throw new InvalidCredentialsException();
		}
		String correoNuevo = request.correoNuevo() == null ? null
				: request.correoNuevo().strip().toLowerCase(java.util.Locale.ROOT);
		if (correoNuevo != null && correoNuevo.isBlank()) correoNuevo = null;
		String claveNueva = request.claveNueva();
		if (correoNuevo == null && (claveNueva == null || claveNueva.isBlank())) {
			throw new ConflictException("Indica un correo nuevo o una contraseña nueva.");
		}
		if (correoNuevo != null && !correoNuevo.equalsIgnoreCase(usuario.getCorreo())
				&& usuarioRepository.existsByCorreoIgnoreCase(correoNuevo)) {
			throw new ConflictException("El correo nuevo ya está asociado a otra cuenta.");
		}
		String claveHash = null;
		if (claveNueva != null && !claveNueva.isBlank()) {
			if (claveNueva.getBytes(StandardCharsets.UTF_8).length > 72) {
				throw new ConflictException("La contraseña supera el límite seguro de 72 bytes.");
			}
			claveHash = passwordEncoder.encode(claveNueva);
		}
		usuario.actualizarCredenciales(correoNuevo, claveHash);
		return respuesta(usuario);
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
