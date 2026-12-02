package com.example.medicion_cloro_api.granja;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/granjas")
@RequiredArgsConstructor
public class GranjaController {

	private final GranjaService granjaService;

	@GetMapping
	public List<GranjaResponse> listar(@AuthenticationPrincipal String correo) {
		return granjaService.listar(correo);
	}
}
