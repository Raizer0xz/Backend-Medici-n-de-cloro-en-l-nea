package com.example.medicion_cloro_api.medicion;

import com.example.medicion_cloro_api.common.ResourceNotFoundException;
import com.example.medicion_cloro_api.common.ConflictException;
import com.example.medicion_cloro_api.punto.Punto;
import com.example.medicion_cloro_api.punto.PuntoService;
import com.example.medicion_cloro_api.usuario.UsuarioRepository;
import com.example.medicion_cloro_api.alerta.AlertaService;
import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
public class MedicionService {

	private final MedicionRepository medicionRepository;
	private final PuntoService puntoService;
	private final AlertaService alertaService;
	private final UsuarioRepository usuarioRepository;
	private final MedicionRevisionService revisionService;

	@Transactional(readOnly = true)
	public List<MedicionResponse> listar(Long puntoId, String correo) {
		List<Medicion> mediciones;
		if (puntoId == null) {
			var actor = usuarioRepository.findByCorreoIgnoreCase(correo)
				.orElseThrow(() -> new ResourceNotFoundException("No se encontró el usuario autenticado."));
			mediciones = medicionRepository.findAll(Sort.by(Sort.Direction.DESC, "fechaHora")).stream()
					.filter(medicion -> actor.esAdministradorPlataforma() || actor.getGranjas().contains(medicion.getPunto().getGranja()))
					.toList();
		} else {
			puntoService.buscarParaMedicion(puntoId, correo);
			mediciones = medicionRepository.findAllByPunto_IdOrderByFechaHoraDesc(puntoId);
		}
		return mediciones.stream().map(MedicionResponse::desde).toList();
	}

	@Transactional(readOnly = true)
	public MedicionResponse obtener(Long id, String correo) {
		Medicion medicion = buscar(id);
		puntoService.buscarParaMedicion(medicion.getPunto().getId(), correo);
		return MedicionResponse.desde(medicion);
	}

	public MedicionResponse crear(MedicionRequest request, String correo, UUID solicitud) {
		Punto punto = puntoService.bloquearParaMedicion(request.puntoId(), correo);
		String solicitudId = solicitud == null ? null : solicitud.toString();
		if (solicitudId != null) {
			var existente = medicionRepository.findByPunto_IdAndRegistradaPorAndSolicitudId(
					punto.getId(), correo, solicitudId);
			if (existente.isPresent()) {
				Medicion medicion = existente.get();
				if (!medicion.coincideSolicitud(request)) {
					throw new ConflictException("La clave de solicitud ya se usó para otra medición.");
				}
				return MedicionResponse.desde(medicion);
			}
		}
		LocalDateTime fechaHora = request.fechaHora() == null ? LocalDateTime.now() : request.fechaHora();
		Medicion medicion = new Medicion();
		medicion.setPunto(punto);
		medicion.setNivelCloroMgL(request.nivelCloroMgL());
		medicion.setFechaHora(fechaHora);
		medicion.setEstado(estado(punto, request.nivelCloroMgL()));
		medicion.setDireccion(direccion(punto, request.nivelCloroMgL()));
		medicion.aplicarDatosTerreno(request);
		medicion.setRegistradaPor(correo);
		medicion.setSolicitudId(solicitudId);
		Medicion guardada = medicionRepository.save(medicion);
		recalcularNivelActual(punto);
		alertaService.actualizarAlerta(guardada);
		return MedicionResponse.desde(guardada);
	}

	public MedicionResponse actualizar(Long id, MedicionRequest request, String correo) {
		Medicion medicion = buscar(id);
		MedicionResponse anterior = MedicionResponse.desde(medicion);
		long idOriginal = medicion.getPunto().getId();
		long idDestino = request.puntoId();
		Punto primero = puntoService.bloquearParaMedicion(Math.min(idOriginal, idDestino), correo);
		Punto segundo = idOriginal == idDestino
				? primero : puntoService.bloquearParaMedicion(Math.max(idOriginal, idDestino), correo);
		Punto original = idOriginal <= idDestino ? primero : segundo;
		Punto punto = idOriginal <= idDestino ? segundo : primero;
		if (alertaService.tieneAlertaAsociada(id)) {
			throw new ConflictException("No se puede editar una medición asociada a una alerta.");
		}
		LocalDateTime fechaHora = request.fechaHora() == null ? medicion.getFechaHora() : request.fechaHora();
		medicion.actualizar(punto, request.nivelCloroMgL(), fechaHora);
		medicion.setEstado(estado(punto, request.nivelCloroMgL()));
		medicion.setDireccion(direccion(punto, request.nivelCloroMgL()));
		medicion.aplicarDatosTerreno(request);
		Medicion guardada = medicionRepository.saveAndFlush(medicion);
		recalcularNivelActual(punto);
		if (!original.getId().equals(punto.getId())) recalcularNivelActual(original);
		alertaService.actualizarAlerta(guardada);
		MedicionResponse posterior = MedicionResponse.desde(guardada);
		revisionService.registrar(MedicionRevision.Tipo.EDICION, correo, anterior, posterior);
		return posterior;
	}

	public void eliminar(Long id, String correo) {
		Medicion medicion = buscar(id);
		Punto punto = puntoService.bloquearParaMedicion(medicion.getPunto().getId(), correo);
		if (alertaService.tieneAlertaAsociada(id)) {
			throw new ConflictException("No se puede eliminar una medición asociada a una alerta.");
		}
		revisionService.registrar(MedicionRevision.Tipo.ELIMINACION, correo, MedicionResponse.desde(medicion), null);
		medicionRepository.delete(medicion);
		recalcularNivelActual(punto);
	}

	private void recalcularNivelActual(Punto punto) {
		var ultima = medicionRepository.findFirstByPunto_IdOrderByFechaHoraDescIdDesc(punto.getId());
		punto.setNivelActual(ultima.map(Medicion::getNivelCloroMgL).orElse(BigDecimal.ZERO));
		punto.setActualizadoEn(ultima.map(Medicion::getFechaHora).orElseGet(LocalDateTime::now));
	}

	private Medicion buscar(Long id) {
		return medicionRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("No existe la medición con id " + id + "."));
	}

	private EstadoCloro estado(Punto punto, java.math.BigDecimal nivel) {
		if (nivel.compareTo(punto.getCriticoBajo()) < 0 || nivel.compareTo(punto.getCriticoAlto()) > 0) {
			return EstadoCloro.CRITICO;
		}
		if (nivel.compareTo(punto.getNormalBajo()) < 0 || nivel.compareTo(punto.getNormalAlto()) > 0) {
			return EstadoCloro.ADVERTENCIA;
		}
		return EstadoCloro.NORMAL;
	}

	private DireccionDesviacion direccion(Punto punto, java.math.BigDecimal nivel) {
		if (nivel.compareTo(punto.getNormalBajo()) < 0) {
			return DireccionDesviacion.INSUFICIENTE;
		}
		if (nivel.compareTo(punto.getNormalAlto()) > 0) {
			return DireccionDesviacion.EXCESIVO;
		}
		return null;
	}
}
