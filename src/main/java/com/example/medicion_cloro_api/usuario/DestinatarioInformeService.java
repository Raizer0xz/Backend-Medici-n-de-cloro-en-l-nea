package com.example.medicion_cloro_api.usuario;

import com.example.medicion_cloro_api.common.ResourceNotFoundException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class DestinatarioInformeService {

	private final UsuarioRepository usuarioRepository;
	private final DestinatarioInformeRepository destinatarioRepository;

	@Transactional(readOnly = true)
	public List<DestinatarioResponse> listar(String correoAutenticado) {
		Usuario usuario = usuario(correoAutenticado);
		return destinatarioRepository.findAllByUsuarioIdOrderByNombreAsc(usuario.getId()).stream()
				.map(DestinatarioResponse::desde).toList();
	}

	public DestinatarioResponse crear(String correoAutenticado, DestinatarioRequest request) {
		return DestinatarioResponse.desde(destinatarioRepository.save(new DestinatarioInforme(usuario(correoAutenticado), request)));
	}

	public DestinatarioResponse actualizar(String correoAutenticado, long id, DestinatarioRequest request) {
		DestinatarioInforme destinatario = buscarPropio(correoAutenticado, id);
		destinatario.actualizar(request);
		return DestinatarioResponse.desde(destinatario);
	}

	public void eliminar(String correoAutenticado, long id) {
		destinatarioRepository.delete(buscarPropio(correoAutenticado, id));
	}

	private DestinatarioInforme buscarPropio(String correoAutenticado, long id) {
		Usuario usuario = usuario(correoAutenticado);
		return destinatarioRepository.findByIdAndUsuarioId(id, usuario.getId())
				.orElseThrow(() -> new ResourceNotFoundException("El destinatario no existe en tu cuenta."));
	}

	private Usuario usuario(String correo) {
		return usuarioRepository.findByCorreoIgnoreCase(correo)
				.orElseThrow(InvalidCredentialsException::new);
	}
}
