package com.example.medicion_cloro_api.granja;

import com.example.medicion_cloro_api.usuario.UsuarioRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GranjaService {

	private final UsuarioRepository usuarioRepository;

	public List<GranjaResponse> listar(String correo) {
		return usuarioRepository.findByCorreoIgnoreCase(correo)
				.map(usuario -> usuario.getGranjas().stream().map(GranjaResponse::desde).toList())
				.orElseGet(List::of);
	}
}
