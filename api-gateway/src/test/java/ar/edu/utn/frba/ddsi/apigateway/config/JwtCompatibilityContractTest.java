package ar.edu.utn.frba.ddsi.apigateway.config;

import static org.assertj.core.api.Assertions.assertThat;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * Fixture de contrato anti-drift para {@link JwtPreCheckFilter}.
 *
 * <p>IMPORTANTE: Este es un fixture de contrato construido manualmente en el módulo
 * {@code api-gateway}; NO invoca las clases emisoras reales ({@code JwtUtil},
 * {@code SystemJwtGenerator}, {@code ActivarCuentaService}, {@code RegistroEntidadBeneficiariaService}
 * ni el nodo JS de n8n), ya que {@code api-gateway} es un módulo WebFlux independiente sin
 * dependencia sobre los microservicios ni sobre {@code common-lib} (que arrastra Servlet).
 *
 * <p>Replica exactamente la estructura, algoritmo (HS256) y claims verificados en los emisores
 * del repositorio para detectar regresiones o divergencias si cambian las reglas del Gateway.
 * Si algún emisor real cambia su formato de token, este fixture debe actualizarse en espejo.
 */
class JwtCompatibilityContractTest {

  private static final String SHARED_SECRET = "clave-compartida-contrato-donatrack-32bytes-min";
  private static final String OTHER_SECRET = "otra-clave-distinta-para-probar-firma-invalida-32b";

  private Key signingKey;
  private JwtPreCheckFilter filter;

  @BeforeEach
  void setUp() {
    this.signingKey = Keys.hmacShaKeyFor(SHARED_SECRET.getBytes(StandardCharsets.UTF_8));
    JwtGatewayProperties props = new JwtGatewayProperties();
    props.setEnabled(true);
    props.setRequireAuthByDefault(false);
    this.filter = new JwtPreCheckFilter(props, SHARED_SECRET);
    this.filter.init();
  }

  @Test
  void contratoJwtUtil_accessTokenValido_esAceptado() {
    // Espeja autenticacion-service JwtUtil.generateAccessToken (L34-49)
    String token = Jwts.builder()
        .setSubject("ph1")
        .setIssuer("autenticacion-service")
        .claim("userId", 2L)
        .claim("rol", "DONANTE")
        .claim("permisos", List.of("VER_DONACION", "EDITAR_PERFIL"))
        .setIssuedAt(new Date())
        .setExpiration(new Date(System.currentTimeMillis() + 15 * 60 * 1000L))
        .signWith(signingKey, SignatureAlgorithm.HS256)
        .compact();

    assertAceptado("/api/donaciones/donaciones", token);
  }

  @Test
  void contratoJwtUtil_refreshToken_esRechazadoCon401() {
    // Espeja autenticacion-service JwtUtil.generateRefreshToken (L51-60)
    String refreshToken = Jwts.builder()
        .setSubject("ph1")
        .setIssuer("autenticacion-service")
        .setIssuedAt(new Date())
        .setExpiration(new Date(System.currentTimeMillis() + 7L * 24 * 60 * 60 * 1000))
        .claim("type", "refresh")
        .signWith(signingKey, SignatureAlgorithm.HS256)
        .compact();

    assertRechazado401("/api/donaciones/donaciones", refreshToken);
  }

  @Test
  void contratoJwtUtil_accessTokenVencido_esRechazadoCon401() {
    String expiredToken = Jwts.builder()
        .setSubject("ph1")
        .setIssuer("autenticacion-service")
        .claim("userId", 2L)
        .claim("rol", "DONANTE")
        .claim("permisos", List.of("VER_DONACION"))
        .setIssuedAt(new Date(System.currentTimeMillis() - 120_000L))
        .setExpiration(new Date(System.currentTimeMillis() - 60_000L))
        .signWith(signingKey, SignatureAlgorithm.HS256)
        .compact();

    assertRechazado401("/api/donaciones/donaciones", expiredToken);
  }

  @Test
  void contratoJwtUtil_accessTokenSinUserId_esRechazadoCon401() {
    String tokenSinUserId = Jwts.builder()
        .setSubject("ph1")
        .setIssuer("autenticacion-service")
        .claim("rol", "DONANTE")
        .claim("permisos", List.of("VER_DONACION"))
        .setIssuedAt(new Date())
        .setExpiration(new Date(System.currentTimeMillis() + 60_000L))
        .signWith(signingKey, SignatureAlgorithm.HS256)
        .compact();

    assertRechazado401("/api/donaciones/donaciones", tokenSinUserId);
  }

  @Test
  void contratoSystemJwtGenerator_tokenM2mValido_esAceptado() {
    // Espeja common-lib SystemJwtGenerator.generarToken (L11-22)
    String m2mToken = Jwts.builder()
        .setSubject("sistema-donaciones")
        .claim("type", "m2m")
        .claim("permisos", List.of("GESTIONAR_DONANTES"))
        .setIssuedAt(new Date())
        .setExpiration(new Date(System.currentTimeMillis() + 60_000L))
        .signWith(signingKey)
        .compact();

    assertAceptado("/api/incentivos/donantes", m2mToken);
  }

  @Test
  void contratoSystemJwtGenerator_tokenM2mSinPrefijoSistema_esRechazadoCon401() {
    String invalidM2m = Jwts.builder()
        .setSubject("donaciones-service")
        .claim("type", "m2m")
        .claim("permisos", List.of("GESTIONAR_DONANTES"))
        .setIssuedAt(new Date())
        .setExpiration(new Date(System.currentTimeMillis() + 60_000L))
        .signWith(signingKey)
        .compact();

    assertRechazado401("/api/incentivos/donantes", invalidM2m);
  }

  @Test
  void contratoN8n_tokenM2mSistemaN8n_esAceptado() {
    // Espeja docs/entrega-2/n8n/automatizacionInsignias.json (L567)
    String n8nToken = Jwts.builder()
        .setSubject("sistema-n8n")
        .claim("type", "m2m")
        .claim("permisos", List.of("EDITAR_PERFIL"))
        .setIssuedAt(new Date())
        .setExpiration(new Date(System.currentTimeMillis() + 300_000L))
        .signWith(signingKey, SignatureAlgorithm.HS256)
        .compact();

    assertAceptado("/api/incentivos/donantes/1/insignias/1", n8nToken);
  }

  @Test
  void contratoFrontendActivacionYRegistro_tokenSistemaConUserIdCero_esAceptado() {
    // Espeja frontend-service ActivarCuentaService.generarSystemToken (L232-242)
    // y RegistroEntidadBeneficiariaService.generarSystemToken (L210-220)
    String frontendSystemToken = Jwts.builder()
        .setSubject("frontend-service")
        .claim("userId", 0L)
        .claim("rol", "ADMIN")
        .claim("permisos", List.of("GESTIONAR_DONANTES", "GESTIONAR_USUARIOS", "EDITAR_PERFIL"))
        .setIssuedAt(new Date())
        .setExpiration(new Date(System.currentTimeMillis() + 60_000L))
        .signWith(signingKey)
        .compact();

    assertAceptado("/api/donaciones/personas-humanas/1", frontendSystemToken);
  }

  @Test
  void contratoFirmaInvalida_tokenFirmadoConOtraClave_esRechazadoCon401() {
    Key wrongKey = Keys.hmacShaKeyFor(OTHER_SECRET.getBytes(StandardCharsets.UTF_8));
    String wrongSignedToken = Jwts.builder()
        .setSubject("ph1")
        .claim("userId", 2L)
        .claim("rol", "DONANTE")
        .setIssuedAt(new Date())
        .setExpiration(new Date(System.currentTimeMillis() + 60_000L))
        .signWith(wrongKey, SignatureAlgorithm.HS256)
        .compact();

    assertRechazado401("/api/donaciones/donaciones", wrongSignedToken);
  }

  private void assertAceptado(String path, String token) {
    AtomicBoolean called = new AtomicBoolean(false);
    MockServerWebExchange exchange = MockServerWebExchange.from(
        MockServerHttpRequest.get(path)
            .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
            .build()
    );

    filter.filter(exchange, ex -> {
      called.set(true);
      return Mono.empty();
    }).block();

    assertThat(called).isTrue();
    assertThat(exchange.getResponse().getStatusCode()).isNull();
  }

  private void assertRechazado401(String path, String token) {
    AtomicBoolean called = new AtomicBoolean(false);
    MockServerWebExchange exchange = MockServerWebExchange.from(
        MockServerHttpRequest.get(path)
            .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
            .build()
    );

    filter.filter(exchange, ex -> {
      called.set(true);
      return Mono.empty();
    }).block();

    assertThat(called).isFalse();
    assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    assertThat(exchange.getResponse().getBodyAsString().block()).isEmpty();
  }
}
