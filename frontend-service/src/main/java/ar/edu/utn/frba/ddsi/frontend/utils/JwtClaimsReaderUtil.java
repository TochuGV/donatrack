package ar.edu.utn.frba.ddsi.frontend.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.Key;

@Component
public class JwtClaimsReaderUtil {
  public static final String CLAIM_USER_ID = "userId";
  public static final String CLAIM_ROL = "rol";
  public static final String CLAIM_PERMISOS = "permisos";

  private final Key key;

  public JwtClaimsReaderUtil(@Value("${jwt.secret}") String secret) {
    this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
  }

  public Claims readClaims(String token) {
    return Jwts.parserBuilder()
      .setSigningKey(key)
      .build()
      .parseClaimsJws(token)
      .getBody();
  }
}
