package com.pos.inventario.security;

import com.pos.inventario.entity.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;

@Service
public class JwtService {

	private final SecretKey key;
	private final long expirationMs;

	public JwtService(@Value("${app.jwt.secret}") String secret,
			@Value("${app.jwt.expiration-minutes}") long expirationMinutes) {
		this.key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
		this.expirationMs = expirationMinutes * 60_000L;
	}

	public String generarToken(Usuario usuario) {
		Instant ahora = Instant.now();
		return Jwts.builder()
				.subject(usuario.getUsername())
				.claim("rol", usuario.getRol().name())
				.claim("nombre", usuario.getNombre())
				.issuedAt(Date.from(ahora))
				.expiration(Date.from(ahora.plusMillis(expirationMs)))
				.signWith(key)
				.compact();
	}

	public String extraerUsername(String token) {
		return parsear(token).getSubject();
	}

	public boolean esValido(String token) {
		try {
			parsear(token);
			return true;
		} catch (JwtException | IllegalArgumentException ex) {
			return false;
		}
	}

	private Claims parsear(String token) {
		return Jwts.parser()
				.verifyWith(key)
				.build()
				.parseSignedClaims(token)
				.getPayload();
	}
}
