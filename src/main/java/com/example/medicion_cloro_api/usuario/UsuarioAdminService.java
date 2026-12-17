package com.example.medicion_cloro_api.usuario;

import com.example.medicion_cloro_api.common.ResourceNotFoundException;
import com.example.medicion_cloro_api.empresa.Empresa;
import com.example.medicion_cloro_api.empresa.EmpresaRepository;
import com.example.medicion_cloro_api.granja.Granja;
import com.example.medicion_cloro_api.granja.GranjaRepository;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class UsuarioAdminService {
	private final UsuarioRepository usuarioRepository;
	private final EmpresaRepository empresaRepository;
	private final GranjaRepository granjaRepository;

	@Transactional(readOnly = true)
	public List<UsuarioAdminResponse> listar(Long empresaId, String correoActor) {
		Usuario actor = usuario(correoActor);
		Empresa empresa = empresa(empresaId);
		verificarAccesoEmpresa(actor, empresa);
		return usuarioRepository.findAllGestionablesByEmpresa(empresaId).stream()
			.filter(target -> target.getRol() != RolUsuario.ADMINISTRADOR_PLATAFORMA && target.getRol() != RolUsuario.JEFATURA)
			.map(target -> UsuarioAdminResponse.desde(target, empresaId)).toList();
	}

	public UsuarioAdminResponse actualizarGranjas(Long usuarioId, ActualizarGranjasRequest request, String correoActor) {
		Usuario actor = usuario(correoActor);
		Empresa empresa = empresa(request.empresaId());
		verificarAccesoEmpresa(actor, empresa);
		Usuario target = usuarioRepository.findById(usuarioId)
			.orElseThrow(() -> new ResourceNotFoundException("No existe el usuario seleccionado."));
		verificarUsuarioGestionable(actor, target);
		if (target.getGranjas().stream().noneMatch(farm ->
				farm.getEmpresa() != null && farm.getEmpresa().getId().equals(empresa.getId()))) {
			throw new AccessDeniedException("El usuario no tiene asignaciones en esta empresa.");
		}
		Set<Long> requestedIds = request.granjasIds();
		Set<Granja> requested = new HashSet<>(granjaRepository.findAllById(requestedIds));
		if (requested.size() != requestedIds.size() || requested.stream().anyMatch(farm -> farm.getEmpresa() == null || !farm.getEmpresa().getId().equals(empresa.getId()))) {
			throw new AccessDeniedException("Las granjas deben pertenecer a la empresa seleccionada.");
		}
		Set<Granja> combined = new HashSet<>(target.getGranjas().stream()
			.filter(farm -> farm.getEmpresa() == null || !farm.getEmpresa().getId().equals(empresa.getId())).toList());
		combined.addAll(requested);
		target.asignarGranjas(combined);
		Set<Empresa> scopes = new HashSet<>();
		combined.stream().map(Granja::getEmpresa).filter(java.util.Objects::nonNull).forEach(scopes::add);
		target.reemplazarEmpresas(scopes);
		return UsuarioAdminResponse.desde(usuarioRepository.save(target), empresa.getId());
	}

	public UsuarioAdminResponse actualizarRol(Long usuarioId, ActualizarRolRequest request, String correoActor) {
		Usuario actor = usuario(correoActor);
		Empresa empresa = empresa(request.empresaId());
		verificarAccesoEmpresa(actor, empresa);
		Usuario target = usuarioRepository.findById(usuarioId)
			.orElseThrow(() -> new ResourceNotFoundException("No existe el usuario seleccionado."));
		verificarUsuarioGestionable(actor, target);
		if (request.rol() == RolUsuario.ADMINISTRADOR_PLATAFORMA || request.rol() == RolUsuario.JEFATURA) {
			throw new AccessDeniedException("El rol de administrador principal solo se asigna mediante el procedimiento de plataforma.");
		}
		if (!actor.esAdministradorPlataforma() && request.rol() == RolUsuario.ADMINISTRADOR) {
			throw new AccessDeniedException("Un administrador de empresa no puede crear ni asignar administradores.");
		}
		if (target.getGranjas().stream().noneMatch(farm -> farm.getEmpresa() != null && farm.getEmpresa().getId().equals(empresa.getId()))) {
			throw new AccessDeniedException("El usuario no tiene asignaciones en esta empresa.");
		}
		if (!actor.esAdministradorPlataforma() && (
				target.getEmpresas().stream().anyMatch(scope -> !actor.administra(scope)) ||
				target.getGranjas().stream().anyMatch(farm ->
						farm.getEmpresa() == null || !actor.administra(farm.getEmpresa())))) {
			throw new AccessDeniedException("El rol es global y requiere administrar todas las empresas del usuario.");
		}
		target.setRol(request.rol());
		return UsuarioAdminResponse.desde(usuarioRepository.save(target), empresa.getId());
	}

	private void verificarUsuarioGestionable(Usuario actor, Usuario target) {
		if (actor.getId().equals(target.getId())) throw new AccessDeniedException("No puedes modificar tus propios permisos.");
		if (target.getRol() == RolUsuario.ADMINISTRADOR_PLATAFORMA || target.getRol() == RolUsuario.JEFATURA) {
			throw new AccessDeniedException("La cuenta seleccionada requiere gestión de plataforma.");
		}
		if (!actor.esAdministradorPlataforma() && target.getRol() == RolUsuario.ADMINISTRADOR) {
			throw new AccessDeniedException("Solo el administrador principal puede gestionar administradores de empresa.");
		}
	}

	private void verificarAccesoEmpresa(Usuario actor, Empresa empresa) {
		if (!actor.esAdministradorPlataforma()
				&& (actor.getRol() != RolUsuario.ADMINISTRADOR && actor.getRol() != RolUsuario.JEFATURA || !actor.administra(empresa))) {
			throw new AccessDeniedException("No tienes permiso para administrar usuarios de esta empresa.");
		}
	}
	private Usuario usuario(String correo) {
		return usuarioRepository.findByCorreoIgnoreCase(correo).orElseThrow(InvalidCredentialsException::new);
	}
	private Empresa empresa(Long id) {
		return empresaRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("No existe la empresa seleccionada."));
	}
}
