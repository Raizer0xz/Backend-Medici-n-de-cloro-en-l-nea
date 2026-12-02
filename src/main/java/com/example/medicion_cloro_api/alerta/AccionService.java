package com.example.medicion_cloro_api.alerta;

import com.example.medicion_cloro_api.common.ConflictException;
import com.example.medicion_cloro_api.medicion.Medicion;
import com.example.medicion_cloro_api.medicion.MedicionRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
public class AccionService {

	private final AccionRepository accionRepository;
	private final AlertaService alertaService;
	private final MedicionRepository medicionRepository;

	@Transactional(readOnly = true)
	public List<AccionResponse> listar(Long alertaId, String correo) {
		alertaService.buscarParaConsulta(alertaId, correo);
		return accionRepository.findAllByAlerta_IdOrderByFechaHoraDesc(alertaId).stream()
				.map(AccionResponse::desde)
				.toList();
	}

	public AccionResponse crear(Long alertaId, AccionRequest request, String correo) {
		Alerta alerta = alertaService.buscarParaAccion(alertaId, correo);
		Medicion medicion = medicionRepository.findFirstByPunto_IdOrderByFechaHoraDesc(alerta.getPunto().getId())
				.orElseThrow(() -> new ConflictException("No se encontró una medición para asociar a la acción."));
		Accion accion = new Accion(alerta, medicion, request.descripcion().trim(), correo);
		return AccionResponse.desde(accionRepository.save(accion));
	}
}
