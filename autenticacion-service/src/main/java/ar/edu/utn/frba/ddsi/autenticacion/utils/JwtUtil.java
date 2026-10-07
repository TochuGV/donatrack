package ar.edu.utn.frba.ddsi.autenticacion.utils;

import ar.edu.utn.frba.ddsi.autenticacion.models.entities.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import io.jsonwebtoken.security.Keys;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;
import java.util.List;

@Component
public class JwtUtil {
  public static final String CLAIM_USER_ID = "userId";
  public static final String CLAIM_ROL = "rol";
  public static final String CLAIM_PERMISOS = "permisos";
  public static final String CLAIM_TYPE = "type";
  public static final String TYPE_REFRESH = "refresh";
  private static final String ISSUER = "autenticacion-service";

  private static final long ACCESS_TOKEN_VALIDITY = 15 * 60 * 1000; // 15 Minutos.
  private static final long REFRESH_TOKEN_VALIDITY = 7 * 24 * 60 * 60 * 1000; // 7 Días.

  private final Key key;

  public JwtUtil(@Value("${jwt.secret}") String secret) {
    this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
  }

  public String generateAccessToken(Usuario usuario) {
    List<String> permisos = usuario.obtenerPermisos().stream()
      .map(Enum::name)
      .toList();

    return Jwts.builder()
      .setSubject(usuario.getNombre())
      .setIssuer(ISSUER)
      .claim(CLAIM_USER_ID, usuario.getId())
      .claim(CLAIM_ROL, usuario.getRol().name())
      .claim(CLAIM_PERMISOS, permisos)
      .setIssuedAt(new Date())
      .setExpiration(new Date(System.currentTimeMillis() + ACCESS_TOKEN_VALIDITY))
      .signWith(key, SignatureAlgorithm.HS256)
      .compact();
  }

  public String generateRefreshToken(String nombre) {
    return Jwts.builder()
      .setSubject(nombre)
      .setIssuer(ISSUER)
      .setIssuedAt(new Date())
      .setExpiration(new Date(System.currentTimeMillis() + REFRESH_TOKEN_VALIDITY))
      .claim(CLAIM_TYPE, TYPE_REFRESH)
      .signWith(key, SignatureAlgorithm.HS256)
      .compact();
  }

  public Claims parseClaims(String token) {
    return Jwts.parserBuilder()
      .setSigningKey(key)
      .build()
      .parseClaimsJws(token)
      .getBody();
  }

  public String validateToken(String token) {
    return this.parseClaims(token).getSubject();
  }
}
