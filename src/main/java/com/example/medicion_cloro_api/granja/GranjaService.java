package com.example.medicion_cloro_api.granja;

import com.example.medicion_cloro_api.common.ResourceNotFoundException;
import com.example.medicion_cloro_api.empresa.Empresa;
import com.example.medicion_cloro_api.empresa.EmpresaRepository;
import com.example.medicion_cloro_api.usuario.Usuario;
import com.example.medicion_cloro_api.usuario.UsuarioRepository;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class GranjaService {
	private final UsuarioRepository usuarioRepository;
	private final GranjaRepository granjaRepository;
	private final EmpresaRepository empresaRepository;

	@Transactional(readOnly = true)
	public List<GranjaResponse> listar(String correo) {
		Usuario actor = usuario(correo);
		List<Granja> granjas;
		if (actor.esAdministradorPlataforma()) {
			granjas = granjaRepository.findAll();
		} else if (actor.getRol() == com.example.medicion_cloro_api.usuario.RolUsuario.ADMINISTRADOR
				|| actor.getRol() == com.example.medicion_cloro_api.usuario.RolUsuario.JEFATURA) {
			var empresaIds = actor.getEmpresas().stream().map(Empresa::getId).collect(Collectors.toSet());
			Map<Long, Granja> autorizadas = new LinkedHashMap<>();
			granjaRepository.findAllById(actor.getGranjas().stream().map(Granja::getId).toList())
				.forEach(granja -> autorizadas.put(granja.getId(), granja));
			if (!empresaIds.isEmpty()) {
				granjaRepository.findDistinctByEmpresa_IdIn(empresaIds)
					.forEach(granja -> autorizadas.put(granja.getId(), granja));
			}
			granjas = List.copyOf(autorizadas.values());
		} else {
			granjas = actor.getGranjas().stream().toList();
		}
		return granjas.stream().map(GranjaResponse::desde).toList();
	}

	public GranjaResponse crear(GranjaRequest request, String correo) {
		Usuario actor = usuario(correo);
		Empresa empresa = empresaRepository.findById(request.empresaId())
			.orElseThrow(() -> new ResourceNotFoundException("No existe la empresa seleccionada."));
		verificarAdministracion(actor, empresa);
		Granja granja = nuevaGranja(request, empresa);
		granja = granjaRepository.save(granja);
		actor.agregarGranja(granja);
		return GranjaResponse.desde(granja);
	}

	public GranjaResponse actualizar(Long id, GranjaRequest request, String correo) {
		Usuario actor = usuario(correo);
		Granja granja = granjaRepository.findById(id)
			.orElseThrow(() -> new ResourceNotFoundException("No existe la granja seleccionada."));
		Empresa empresa = empresaRepository.findById(request.empresaId())
			.orElseThrow(() -> new ResourceNotFoundException("No existe la empresa seleccionada."));
		if (granja.getEmpresa() == null) {
			if (!actor.getGranjas().contains(granja)) throw new AccessDeniedException("Farm access denied.");
		} else {
			verificarAdministracion(actor, granja.getEmpresa());
		}
		verificarAdministracion(actor, empresa);
		granja.actualizar(request.nombre().strip(), empresa, limpiar(request.logoUrl()), limpiar(request.ubicacion()),
			request.latitud(), request.longitud());
		return GranjaResponse.desde(granjaRepository.save(granja));
	}

	private Granja nuevaGranja(GranjaRequest request, Empresa empresa) {
		Granja granja = new Granja();
		granja.actualizar(request.nombre().strip(), empresa, limpiar(request.logoUrl()), limpiar(request.ubicacion()),
			request.latitud(), request.longitud());
		return granja;
	}
	private void verificarAdministracion(Usuario actor, Empresa empresa) {
		if (empresa == null || !actor.administra(empresa)) throw new AccessDeniedException("No administras esta empresa.");
	}
	private Usuario usuario(String correo) {
		return usuarioRepository.findByCorreoIgnoreCase(correo)
			.orElseThrow(() -> new ResourceNotFoundException("No se encontrÃ³ el usuario autenticado."));
	}
	private String limpiar(String value) { return value == null || value.isBlank() ? null : value.strip(); }
}
