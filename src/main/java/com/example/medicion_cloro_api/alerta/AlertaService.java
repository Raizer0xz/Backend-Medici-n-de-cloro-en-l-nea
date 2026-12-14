package com.example.medicion_cloro_api.alerta;

import com.example.medicion_cloro_api.common.ConflictException;
import com.example.medicion_cloro_api.common.ResourceNotFoundException;
import com.example.medicion_cloro_api.medicion.EstadoCloro;
import com.example.medicion_cloro_api.medicion.Medicion;
import com.example.medicion_cloro_api.medicion.MedicionRepository;
import com.example.medicion_cloro_api.punto.Punto;
import com.example.medicion_cloro_api.punto.PuntoService;
import com.example.medicion_cloro_api.usuario.RolUsuario;
import com.example.medicion_cloro_api.usuario.Usuario;
import com.example.medicion_cloro_api.usuario.UsuarioRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
public class AlertaService {

	private final AlertaRepository alertaRepository;
	private final AccionRepository accionRepository;
	private final MedicionRepository medicionRepository;
	private final UsuarioRepository usuarioRepository;
	private final PuntoService puntoService;

	@Transactional(readOnly = true)
	public List<AlertaResponse> listar(String correo) {
		return alertaRepository.findAllByOrderByFechaHoraDesc().stream()
				.filter(alerta -> tieneAcceso(alerta.getPunto(), correo))
				.map(alerta -> AlertaResponse.desde(alerta, accionRepository.existsByAlerta_Id(alerta.getId())))
				.toList();
	}

	@Transactional(readOnly = true)
	public AlertaResponse obtener(Long id, String correo) {
		Alerta alerta = buscar(id);
		puntoService.buscarParaMedicion(alerta.getPunto().getId(), correo);
		return AlertaResponse.desde(alerta, accionRepository.existsByAlerta_Id(id));
	}

	public AlertaResponse cerrar(Long id, String correo) {
		Alerta alerta = buscar(id);
		Punto punto = puntoService.buscarParaMedicion(alerta.getPunto().getId(), correo);
		Usuario usuario = usuario(correo);
		if (usuario.getRol() != RolUsuario.SUPERVISOR && usuario.getRol() != RolUsuario.JEFATURA && usuario.getRol() != RolUsuario.ADMINISTRADOR && !usuario.esAdministradorPlataforma()) {
			throw new AccessDeniedException("Solo supervisión o jefatura pueden cerrar alertas.");
		}
		if (alerta.isAtendida()) {
			throw new ConflictException("La alerta ya está cerrada.");
		}
		if (!accionRepository.existsByAlerta_Id(id)) {
			throw new ConflictException("Registra una acción correctiva antes de cerrar la alerta.");
		}
		Medicion ultima = medicionRepository.findFirstByPunto_IdOrderByFechaHoraDesc(punto.getId())
				.orElseThrow(() -> new ConflictException("El punto todavía no tiene una medición de verificación."));
		if (ultima.getEstado() != EstadoCloro.NORMAL) {
			throw new ConflictException("La última medición debe estar dentro del rango normal para cerrar la alerta.");
		}
		alerta.setAtendida(true);
		alerta.setCerradaPor(usuario.getCorreo());
		alerta.setMedicionVerificada(ultima);
		accionRepository.findAllByAlerta_IdOrderByFechaHoraDesc(id)
				.forEach(accion -> accion.setEstado("CERRADA"));
		return AlertaResponse.desde(alertaRepository.save(alerta), true);
	}

	public void actualizarAlerta(Medicion medicion) {
		if (medicion.getEstado() == EstadoCloro.NORMAL) {
			return;
		}
		Punto punto = medicion.getPunto();
		Alerta alerta = alertaRepository
				.findFirstByPunto_IdAndAtendidaFalseOrderByFechaHoraDesc(punto.getId())
				.orElseGet(() -> new Alerta(punto, medicion));
		alerta.actualizar(medicion);
		alertaRepository.save(alerta);
	}

	@Transactional(readOnly = true)
	public boolean tieneAlertaAsociada(Long medicionId) {
		return alertaRepository.existsByMedicion_Id(medicionId);
	}

	@Transactional(readOnly = true)
	public Alerta buscarParaAccion(Long id, String correo) {
		Alerta alerta = buscarParaConsulta(id, correo);
		if (alerta.isAtendida()) {
			throw new ConflictException("No se pueden registrar acciones en una alerta cerrada.");
		}
		return alerta;
	}

	@Transactional(readOnly = true)
	public Alerta buscarParaConsulta(Long id, String correo) {
		Alerta alerta = buscar(id);
		puntoService.buscarParaMedicion(alerta.getPunto().getId(), correo);
		return alerta;
	}

	private Alerta buscar(Long id) {
		return alertaRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("No existe la alerta con id " + id + "."));
	}

	private Usuario usuario(String correo) {
		return usuarioRepository.findByCorreoIgnoreCase(correo)
				.orElseThrow(() -> new ResourceNotFoundException("No se encontró el usuario autenticado."));
	}

	private boolean tieneAcceso(Punto punto, String correo) {
		return usuario(correo).esAdministradorPlataforma() || punto.getGranja().getUsuarios().stream()
				.anyMatch(usuario -> usuario.getCorreo().equalsIgnoreCase(correo));
	}
}
