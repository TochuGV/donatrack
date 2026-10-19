package ar.edu.utn.frba.ddsi.common.utils;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;

public class SystemJwtGenerator {

  public static String generarToken(String subject, List<String> permisos, String secretKey) {
    long tiempoExpiracion = 60000; // 1 minuto de validez

    return Jwts.builder()
        .setSubject(subject)
        .claim("type", "m2m")
        .claim("permisos", permisos)
        .setIssuedAt(new Date())
        .setExpiration(new Date(System.currentTimeMillis() + tiempoExpiracion))
        .signWith(Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8)))
        .compact();
  }
}
