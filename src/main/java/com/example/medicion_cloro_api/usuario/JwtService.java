package com.example.medicion_cloro_api.usuario;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.security.Key;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class JwtService {

	private static final Duration TOKEN_LIFETIME = Duration.ofHours(8);
	private final Key signingKey;

	public JwtService(@Value("${app.jwt.secret:}") String configuredSecret) {
		if (configuredSecret == null || configuredSecret.isBlank()) {
			this.signingKey = Jwts.SIG.HS256.key().build();
			log.warn("No app.jwt.secret configured; using an ephemeral development key. Tokens expire after restart.");
			return;
		}
		byte[] keyBytes = Decoders.BASE64.decode(configuredSecret);
		if (keyBytes.length < 32) {
			throw new IllegalArgumentException("app.jwt.secret must be Base64 encoded and contain at least 256 bits.");
		}
		this.signingKey = Keys.hmacShaKeyFor(keyBytes);
	}

	public String crearToken(Usuario usuario) {
		Instant now = Instant.now();
		return Jwts.builder()
				.subject(usuario.getCorreo())
				.claim("rol", usuario.getRol().name())
				.claim("cv", usuario.versionCredenciales())
				.issuedAt(Date.from(now))
				.expiration(Date.from(now.plus(TOKEN_LIFETIME)))
				.signWith(signingKey)
				.compact();
	}

	public Claims validar(String token) {
		return Jwts.parser()
				.verifyWith((javax.crypto.SecretKey) signingKey)
				.build()
				.parseSignedClaims(token)
				.getPayload();
	}

	public long expiraEnSegundos() {
		return TOKEN_LIFETIME.toSeconds();
	}
}
