package com.example.medicion_cloro_api.punto;

import com.example.medicion_cloro_api.common.ConflictException;
import com.example.medicion_cloro_api.common.ResourceNotFoundException;
import com.example.medicion_cloro_api.granja.Granja;
import com.example.medicion_cloro_api.granja.GranjaRepository;
import com.example.medicion_cloro_api.medicion.MedicionRepository;
import com.example.medicion_cloro_api.medicion.MedicionRevisionRepository;
import com.example.medicion_cloro_api.usuario.RolUsuario;
import com.example.medicion_cloro_api.usuario.Usuario;
import com.example.medicion_cloro_api.usuario.UsuarioRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
public class PuntoService {

	private final PuntoRepository puntoRepository;
	private final GranjaRepository granjaRepository;
	private final MedicionRepository medicionRepository;
	private final MedicionRevisionRepository revisionRepository;
	private final UsuarioRepository usuarioRepository;

	@Transactional(readOnly = true)
	public List<PuntoResponse> listar(String correo) {
		Usuario actor = usuario(correo);
		Set<Long> granjasIds = actor.getGranjas().stream().map(Granja::getId).collect(java.util.stream.Collectors.toSet());
		return puntoRepository.findAll().stream()
				.filter(punto -> actor.esAdministradorPlataforma() || granjasIds.contains(punto.getGranja().getId()))
				.map(PuntoResponse::desde)
				.toList();
	}

	@Transactional(readOnly = true)
	public PuntoResponse obtener(Long id, String correo) {
		Punto punto = buscar(id);
		verificarAcceso(punto, correo);
		return PuntoResponse.desde(punto);
	}

	public PuntoResponse crear(PuntoRequest request, String correo) {
		Granja granja = buscarGranja(request.granjaId());
		verificarAcceso(granja, correo);
		validarRango(request);

		Punto punto = new Punto();
		punto.setGranja(granja);
		aplicar(punto, request);
		punto.setNivelActual(BigDecimal.ZERO);
		punto.setActualizadoEn(java.time.LocalDateTime.now());
		return PuntoResponse.desde(puntoRepository.save(punto));
	}

	public PuntoResponse actualizar(Long id, PuntoRequest request, String correo) {
		Punto punto = bloquearParaMedicion(id, correo);
		Granja granja = buscarGranja(request.granjaId());
		verificarAcceso(granja, correo);
		if (!punto.getGranja().getId().equals(granja.getId()) && tieneHistorial(id)) {
			throw new ConflictException("No se puede trasladar un punto con mediciones o revisiones a otra granja.");
		}
		validarRango(request);
		aplicar(punto, request);
		punto.setGranja(granja);
		return PuntoResponse.desde(puntoRepository.save(punto));
	}

	public void eliminar(Long id, String correo) {
		Punto punto = bloquearParaMedicion(id, correo);
		if (tieneHistorial(id)) {
			throw new ConflictException("No se puede eliminar el punto porque tiene mediciones o revisiones asociadas.");
		}
		puntoRepository.delete(punto);
	}

	private boolean tieneHistorial(Long id) {
		return medicionRepository.existsByPunto_Id(id)
				|| revisionRepository.existsByPuntoAnteriorIdOrPuntoPosteriorId(id, id);
	}

	@Transactional(readOnly = true)
	public Punto buscarParaMedicion(Long id, String correo) {
		Punto punto = buscar(id);
		verificarAcceso(punto, correo);
		return punto;
	}

	public Punto bloquearParaMedicion(Long id, String correo) {
		Punto punto = puntoRepository.findLockedById(id)
				.orElseThrow(() -> new ResourceNotFoundException("No existe el punto con id " + id + "."));
		verificarAcceso(punto, correo);
		return punto;
	}

	private void aplicar(Punto punto, PuntoRequest request) {
		String codigo = texto(request.codigo(), "P-" + request.granjaId() + "-" + request.nombre().hashCode());
		String galpon = texto(request.galpon(), texto(request.ubicacion(), "Área general"));
		String tipo = texto(request.tipo(), "Bebedero");
		punto.actualizar(
				punto.getGranja(),
				request.nombre().trim(),
				limpiar(request.ubicacion()),
				request.densidad().trim(),
				codigo,
				galpon,
				tipo,
				valor(request.criticoBajo(), "2.0"),
				valor(request.normalBajo(), "3.0"),
				valor(request.normalAlto(), "5.0"),
				valor(request.criticoAlto(), "6.0"));
	}

	private void validarRango(PuntoRequest request) {
		BigDecimal criticoBajo = valor(request.criticoBajo(), "2.0");
		BigDecimal normalBajo = valor(request.normalBajo(), "3.0");
		BigDecimal normalAlto = valor(request.normalAlto(), "5.0");
		BigDecimal criticoAlto = valor(request.criticoAlto(), "6.0");
		if (criticoBajo.compareTo(normalBajo) >= 0
				|| normalBajo.compareTo(normalAlto) >= 0
				|| normalAlto.compareTo(criticoAlto) >= 0) {
			throw new ConflictException("El rango debe cumplir: crítico bajo < normal bajo < normal alto < crítico alto.");
		}
	}

	private Usuario usuario(String correo) {
		return usuarioRepository.findByCorreoIgnoreCase(correo)
				.orElseThrow(() -> new ResourceNotFoundException("No se encontró el usuario autenticado."));
	}

	private Punto buscar(Long id) {
		return puntoRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("No existe el punto con id " + id + "."));
	}

	private Granja buscarGranja(Long id) {
		return granjaRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("No existe la granja con id " + id + "."));
	}

	private void verificarAcceso(Punto punto, String correo) {
		verificarAcceso(punto.getGranja(), correo);
	}

	private void verificarAcceso(Granja granja, String correo) {
		Usuario actor = usuario(correo);
		if (!actor.esAdministradorPlataforma() && !actor.getGranjas().contains(granja)) {
			throw new AccessDeniedException("No tienes acceso a esta granja.");
		}
	}

	private String limpiar(String valor) {
		return valor == null || valor.isBlank() ? null : valor.trim();
	}

	private String texto(String valor, String fallback) {
		return valor == null || valor.isBlank() ? fallback : valor.trim();
	}

	private BigDecimal valor(BigDecimal valor, String fallback) {
		return valor == null ? new BigDecimal(fallback) : valor;
	}
}
