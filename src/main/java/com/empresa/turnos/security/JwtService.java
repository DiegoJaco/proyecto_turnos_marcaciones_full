package com.empresa.turnos.security;

import com.empresa.turnos.entity.Colaborador;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;

@Service
public class JwtService {

  @Value("${jwt.secret}")
  private String secret;

  private Key key() {
    return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
  }

  public String generate(Colaborador c) {
    Instant now = Instant.now();
    return Jwts.builder()
        .setSubject(c.getDocumento())
        .claim("id", c.getId())
        .claim("rol", c.getRol().name())
        .claim("nombre", (c.getNombres()+" "+c.getApellidos()).trim())
        .setIssuedAt(Date.from(now))
        .setExpiration(Date.from(now.plus(8, ChronoUnit.HOURS)))
        .signWith(key(), SignatureAlgorithm.HS256)
        .compact();
  }

  public Jws<Claims> parse(String token) {
    return Jwts.parserBuilder().setSigningKey(key()).build().parseClaimsJws(token);
  }
}
