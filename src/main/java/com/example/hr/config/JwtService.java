package com.example.hr.config;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.Map;

@Component
public class JwtService {

  private final SecretKey key;
  private final long ttlMillis;

  public JwtService(@Value("${app.jwt.secret}") String secret,
                    @Value("${app.jwt.ttlMinutes}") long ttlMinutes) {
    this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    this.ttlMillis = ttlMinutes * 60_000L;
  }

  public String issueToken(UserPrincipal principal) {
    Instant now = Instant.now();
    return Jwts.builder()
      .subject(principal.getUsername())
      .claims(Map.of(
        "uid", principal.getId(),
        "role", principal.getRole().name(),
        "employeeId", principal.getEmployeeId() == null ? "" : principal.getEmployeeId()
      ))
      .issuedAt(Date.from(now))
      .expiration(Date.from(now.plusMillis(ttlMillis)))
      .signWith(key)
      .compact();
  }

  public String getUsername(String token) {
    return Jwts.parser().verifyWith(key).build()
      .parseSignedClaims(token).getPayload().getSubject();
  }
}
