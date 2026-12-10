package com.example.medicion_cloro_api.usuario;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

	private final JwtService jwtService;
	private final UsuarioRepository usuarios;

	public JwtAuthenticationFilter(JwtService jwtService, UsuarioRepository usuarios) {
		this.jwtService = jwtService;
		this.usuarios = usuarios;
	}

	@Override
	protected void doFilterInternal(
			HttpServletRequest request,
			HttpServletResponse response,
			FilterChain filterChain) throws ServletException, IOException {
		String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);
		if (authorization == null || !authorization.startsWith("Bearer ")) {
			filterChain.doFilter(request, response);
			return;
		}

		String token = authorization.substring(7).trim();
		try {
			Claims claims = jwtService.validar(token);
			String email = claims.getSubject();
			Long version = claims.get("cv", Long.class);
			var usuario = email == null ? java.util.Optional.<Usuario>empty() : usuarios.findByCorreoIgnoreCase(email);
			if (usuario.isEmpty() || usuario.get().versionCredenciales() != (version == null ? 0L : version)) {
				response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Token inválido.");
				return;
			}
			var authentication = new UsernamePasswordAuthenticationToken(
					email,
					null,
					List.of(new SimpleGrantedAuthority("ROLE_" + usuario.get().getRol().name())));
			SecurityContextHolder.getContext().setAuthentication(authentication);
		} catch (JwtException | IllegalArgumentException exception) {
			SecurityContextHolder.clearContext();
			response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Token inválido o expirado.");
			return;
		}
		filterChain.doFilter(request, response);
	}
}
