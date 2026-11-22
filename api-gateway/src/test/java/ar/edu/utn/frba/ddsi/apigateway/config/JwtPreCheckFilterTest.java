package ar.edu.utn.frba.ddsi.apigateway.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import reactor.core.publisher.Mono;

class JwtPreCheckFilterTest {

  private static final String TEST_SECRET = "clave-secreta-de-prueba-con-al-menos-32-bytes-utf8";

  @Test
  void init_fallaFastSiEnabledYSecretVacio() {
    JwtGatewayProperties props = new JwtGatewayProperties();
    props.setEnabled(true);

    JwtPreCheckFilter filter = new JwtPreCheckFilter(props, "");
    assertThatThrownBy(filter::init)
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("jwt.secret");
  }

  @Test
  void init_fallaFastSiEnabledYSecretMenorA32Bytes() {
    JwtGatewayProperties props = new JwtGatewayProperties();
    props.setEnabled(true);

    JwtPreCheckFilter filter = new JwtPreCheckFilter(props, "secreto-corto-31-bytes-12345678");
    assertThatThrownBy(filter::init)
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("32 bytes");
  }

  @Test
  void init_noFallaSiFiltroDeshabilitadoSinSecret() {
    JwtGatewayProperties props = new JwtGatewayProperties();
    props.setEnabled(false);

    JwtPreCheckFilter filter = new JwtPreCheckFilter(props, "");
    filter.init();

    AtomicBoolean called = new AtomicBoolean(false);
    MockServerWebExchange exchange = MockServerWebExchange.from(
        MockServerHttpRequest.get("/api/donaciones/donaciones").build()
    );

    filter.filter(exchange, chainMarcador(called, null)).block();
    assertThat(called).isTrue();
  }

  @Test
  void getOrder_correDespuesDeRateLimiter() {
    JwtPreCheckFilter filter = crearFiltro(false);
    assertThat(filter.getOrder()).isEqualTo(Ordered.HIGHEST_PRECEDENCE + 20);
  }

  @Test
  void modo2PorDefecto_sinAuthorizationDejaPasarAlMicroservicio() {
    JwtPreCheckFilter filter = crearFiltro(false);
    AtomicBoolean called = new AtomicBoolean(false);

    MockServerWebExchange exchange = MockServerWebExchange.from(
        MockServerHttpRequest.get("/api/donaciones/donaciones").build()
    );

    filter.filter(exchange, chainMarcador(called, null)).block();
    assertThat(called).isTrue();
    assertThat(exchange.getResponse().getStatusCode()).isNull();
  }

  @Test
  void modo2PorDefecto_prefijoBearerCaseSensitive_minusculaSeIgnoraComoEnServicios() {
    JwtPreCheckFilter filter = crearFiltro(false);
    AtomicBoolean called = new AtomicBoolean(false);

    MockServerWebExchange exchange = MockServerWebExchange.from(
        MockServerHttpRequest.get("/api/donaciones/donaciones")
            .header(HttpHeaders.AUTHORIZATION, "bearer token-en-minuscula")
            .build()
    );

    filter.filter(exchange, chainMarcador(called, null)).block();
    assertThat(called).isTrue();
  }

  @Test
  void modo2PorDefecto_bearerInvalidoRechazaCon401YCuerpoVacio() {
    JwtPreCheckFilter filter = crearFiltro(false);
    AtomicBoolean called = new AtomicBoolean(false);

    MockServerWebExchange exchange = MockServerWebExchange.from(
        MockServerHttpRequest.get("/api/donaciones/donaciones")
            .header(HttpHeaders.AUTHORIZATION, "Bearer no-es-un-jwt")
            .build()
    );

    filter.filter(exchange, chainMarcador(called, null)).block();

    assertThat(called).isFalse();
    assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    assertThat(exchange.getResponse().getBodyAsString().block()).isEmpty();
  }

  @Test
  void modo2PorDefecto_bearerVacioRechazaCon401() {
    JwtPreCheckFilter filter = crearFiltro(false);
    AtomicBoolean called = new AtomicBoolean(false);

    MockServerWebExchange exchange = MockServerWebExchange.from(
        MockServerHttpRequest.get("/api/donaciones/donaciones")
            .header(HttpHeaders.AUTHORIZATION, "Bearer    ")
            .build()
    );

    filter.filter(exchange, chainMarcador(called, null)).block();

    assertThat(called).isFalse();
    assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
  }

  @Test
  void modo2PorDefecto_tokenValidoReenviaAuthorizationIntacto() {
    JwtPreCheckFilter filter = crearFiltro(false);
    String token = firmarTokenUsuario(2L, 60_000L, TEST_SECRET);
    String expectedHeader = "Bearer " + token;
    AtomicBoolean called = new AtomicBoolean(false);
    AtomicReference<String> forwardedHeader = new AtomicReference<>();

    MockServerWebExchange exchange = MockServerWebExchange.from(
        MockServerHttpRequest.get("/api/donaciones/donaciones")
            .header(HttpHeaders.AUTHORIZATION, expectedHeader)
            .build()
    );

    filter.filter(exchange, chainMarcador(called, forwardedHeader)).block();

    assertThat(called).isTrue();
    assertThat(forwardedHeader.get()).isEqualTo(expectedHeader);
  }

  @Test
  void skipValidationPaths_permiteRefreshAunqueVengaBearerVencido() {
    JwtPreCheckFilter filter = crearFiltro(true);
    String tokenVencido = firmarTokenUsuario(2L, -10_000L, TEST_SECRET);
    AtomicBoolean called = new AtomicBoolean(false);

    MockServerWebExchange exchange = MockServerWebExchange.from(
        MockServerHttpRequest.post("/api/auth/auth/refresh")
            .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenVencido)
            .build()
    );

    filter.filter(exchange, chainMarcador(called, null)).block();
    assertThat(called).isTrue();
  }

  @Test
  void optionsPreflight_pasaSinTokenInclusoEnModo1() {
    JwtPreCheckFilter filter = crearFiltro(true);
    AtomicBoolean called = new AtomicBoolean(false);

    MockServerWebExchange exchange = MockServerWebExchange.from(
        MockServerHttpRequest.method(HttpMethod.OPTIONS, "/api/donaciones/donaciones").build()
    );

    filter.filter(exchange, chainMarcador(called, null)).block();
    assertThat(called).isTrue();
  }

  @Test
  void modo1_rutaPrivadaSinTokenRechazaCon401YCuerpoVacio() {
    JwtPreCheckFilter filter = crearFiltro(true);
    AtomicBoolean called = new AtomicBoolean(false);

    MockServerWebExchange exchange = MockServerWebExchange.from(
        MockServerHttpRequest.get("/api/donaciones/donaciones").build()
    );

    filter.filter(exchange, chainMarcador(called, null)).block();

    assertThat(called).isFalse();
    assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    assertThat(exchange.getResponse().getBodyAsString().block()).isEmpty();
  }

  @Test
  void modo1_rutaPublicaSoloGet_permiteGetYRechazaPostSinToken() {
    JwtPreCheckFilter filter = crearFiltro(true);

    AtomicBoolean getCalled = new AtomicBoolean(false);
    MockServerWebExchange getExchange = MockServerWebExchange.from(
        MockServerHttpRequest.get("/api/donaciones/necesidades/42").build()
    );
    filter.filter(getExchange, chainMarcador(getCalled, null)).block();
    assertThat(getCalled).isTrue();

    AtomicBoolean postCalled = new AtomicBoolean(false);
    MockServerWebExchange postExchange = MockServerWebExchange.from(
        MockServerHttpRequest.post("/api/donaciones/necesidades").build()
    );
    filter.filter(postExchange, chainMarcador(postCalled, null)).block();
    assertThat(postCalled).isFalse();
    assertThat(postExchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
  }

  @Test
  void modo1_rutaPublicaConWildcardDeSegmento_matcheaCorrectamente() {
    JwtPreCheckFilter filter = crearFiltro(true);
    AtomicBoolean called = new AtomicBoolean(false);

    MockServerWebExchange exchange = MockServerWebExchange.from(
        MockServerHttpRequest.get("/api/donaciones/entidades-beneficiarias/7/donaciones-recibidas").build()
    );

    filter.filter(exchange, chainMarcador(called, null)).block();
    assertThat(called).isTrue();
  }

  @Test
  void modo1_rutaPublicaSinMetodoRestringido_permitePostSinToken() {
    JwtPreCheckFilter filter = crearFiltro(true);
    AtomicBoolean called = new AtomicBoolean(false);

    MockServerWebExchange exchange = MockServerWebExchange.from(
        MockServerHttpRequest.post("/api/incentivos/callbacks").build()
    );

    filter.filter(exchange, chainMarcador(called, null)).block();
    assertThat(called).isTrue();
  }

  @Test
  void modo1_bearerEnMinusculaEnRutaPrivada_rechazaCon401() {
    JwtPreCheckFilter filter = crearFiltro(true);
    String token = firmarTokenUsuario(2L, 60_000L, TEST_SECRET);
    AtomicBoolean called = new AtomicBoolean(false);

    MockServerWebExchange exchange = MockServerWebExchange.from(
        MockServerHttpRequest.get("/api/donaciones/donaciones")
            .header(HttpHeaders.AUTHORIZATION, "bearer " + token)
            .build()
    );

    filter.filter(exchange, chainMarcador(called, null)).block();
    assertThat(called).isFalse();
    assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
  }

  private JwtPreCheckFilter crearFiltro(boolean requireAuthByDefault) {
    JwtGatewayProperties props = new JwtGatewayProperties();
    props.setEnabled(true);
    props.setRequireAuthByDefault(requireAuthByDefault);
    props.setSkipValidationPaths(List.of("/api/auth/auth", "/api/auth/auth/refresh"));
    props.setPublicRoutes(List.of(
        new JwtGatewayProperties.PublicRoute("GET", "/actuator/health"),
        new JwtGatewayProperties.PublicRoute("GET", "/api/donaciones/necesidades/**"),
        new JwtGatewayProperties.PublicRoute("GET", "/api/donaciones/entidades-beneficiarias/*/donaciones-recibidas"),
        new JwtGatewayProperties.PublicRoute(null, "/api/incentivos/callbacks/**")
    ));
    JwtPreCheckFilter filter = new JwtPreCheckFilter(props, TEST_SECRET);
    filter.init();
    return filter;
  }

  private GatewayFilterChain chainMarcador(AtomicBoolean called, AtomicReference<String> authHeaderCapture) {
    return exchange -> {
      called.set(true);
      if (authHeaderCapture != null) {
        authHeaderCapture.set(exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION));
      }
      return Mono.empty();
    };
  }

  private String firmarTokenUsuario(Long userId, long validityMs, String secret) {
    return Jwts.builder()
        .setSubject("ph1")
        .setIssuer("autenticacion-service")
        .claim("userId", userId)
        .claim("rol", "DONANTE")
        .claim("permisos", List.of("VER_DONACION"))
        .setIssuedAt(new Date())
        .setExpiration(new Date(System.currentTimeMillis() + validityMs))
        .signWith(Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8)), SignatureAlgorithm.HS256)
        .compact();
  }
}
