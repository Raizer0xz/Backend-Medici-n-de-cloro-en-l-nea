package com.example.medicion_cloro_api.empresa;

import com.example.medicion_cloro_api.common.ResourceNotFoundException;
import com.example.medicion_cloro_api.usuario.RolUsuario;
import com.example.medicion_cloro_api.usuario.Usuario;
import com.example.medicion_cloro_api.usuario.UsuarioRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class EmpresaService {
	private final EmpresaRepository empresaRepository;
	private final UsuarioRepository usuarioRepository;

	@Transactional(readOnly = true)
	public List<EmpresaResponse> listar(String correo) {
		Usuario actor = usuario(correo);
		var empresas = actor.esAdministradorPlataforma() ? empresaRepository.findAll() : actor.getEmpresas();
		return empresas.stream().map(EmpresaResponse::desde).toList();
	}
	public EmpresaResponse crear(EmpresaRequest request, String correo) {
		Usuario actor = usuario(correo);
		if (actor.getRol() != RolUsuario.JEFATURA && !actor.esAdministradorPlataforma()) throw new AccessDeniedException("Solo el administrador principal puede crear empresas.");
		Empresa empresa = empresaRepository.save(new Empresa(request.nombre().strip()));
		empresa.actualizar(request.nombre().strip(), limpiar(request.logoUrl()), limpiar(request.ubicacion()),
			request.latitud(), request.longitud());
		actor.agregarEmpresa(empresa);
		return EmpresaResponse.desde(empresa);
	}
	public EmpresaResponse actualizar(Long id, EmpresaRequest request, String correo) {
		Usuario actor = usuario(correo);
		Empresa empresa = empresaRepository.findById(id)
			.orElseThrow(() -> new ResourceNotFoundException("No existe la empresa seleccionada."));
		verificarAdministracion(actor, empresa);
		empresa.actualizar(request.nombre().strip(), limpiar(request.logoUrl()), limpiar(request.ubicacion()),
			request.latitud(), request.longitud());
		return EmpresaResponse.desde(empresaRepository.save(empresa));
	}
	private Usuario usuario(String correo) {
		return usuarioRepository.findByCorreoIgnoreCase(correo)
			.orElseThrow(() -> new ResourceNotFoundException("No se encontrÃ³ el usuario autenticado."));
	}
	private void verificarJefatura(Usuario actor) {
		if (actor.getRol() != RolUsuario.JEFATURA && actor.getRol() != RolUsuario.ADMINISTRADOR && !actor.esAdministradorPlataforma()) throw new AccessDeniedException("Only authorized administration can manage companies.");
	}
	private void verificarAdministracion(Usuario actor, Empresa empresa) {
		verificarJefatura(actor);
		if (!actor.administra(empresa)) throw new AccessDeniedException("No administras esta empresa.");
	}
	private String limpiar(String value) { return value == null || value.isBlank() ? null : value.strip(); }
}
