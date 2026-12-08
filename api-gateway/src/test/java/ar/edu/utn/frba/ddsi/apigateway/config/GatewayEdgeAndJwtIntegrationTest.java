package ar.edu.utn.frba.ddsi.apigateway.config;

import static org.assertj.core.api.Assertions.assertThat;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Date;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import reactor.core.publisher.Mono;

@SpringBootTest(properties = {
    "eureka.client.enabled=false",
    "jwt.secret=diagnostic-test-secret-key-at-least-32-bytes-utf8"
})
class GatewayEdgeAndJwtIntegrationTest {

  private static final String SECRET = "diagnostic-test-secret-key-at-least-32-bytes-utf8";

  @Autowired
  private JwtGatewayProperties yamlProperties;

  @Autowired
  private EdgeSecurityProperties edgeProperties;

  @Autowired
  private EdgeSecurityFilter realEdgeSecurityFilter;

  @Autowired
  private JwtPreCheckFilter realMode2Filter;

  @Autowired
  private RateLimiterConfig realRateLimiter;

  @Test
  void verificar1_actuatorMicroserviciosBloqueadoPorEdgeCon404Vacio_sinYConToken() {
    // Confirmar binding del YAML real y defaults de EdgeSecurityProperties
    assertThat(yamlProperties.isRequireAuthByDefault()).isFalse();
    assertThat(yamlProperties.getPublicRoutes())
        .noneMatch(r -> r.getPath() != null && r.getPath().contains("prometheus"));
    assertThat(edgeProperties.getBlockedPaths()).contains("/api/*/actuator/**");

    // Modo 2 sin token: GET /api/donaciones/actuator/prometheus -> 404 cuerpo vacío en el borde
    AtomicBoolean passedMode2Anon = new AtomicBoolean(false);
    MockServerWebExchange exMode2 = MockServerWebExchange.from(
        MockServerHttpRequest.get("/api/donaciones/actuator/prometheus").build()
    );
    ejecutarPipeline(realEdgeSecurityFilter, realMode2Filter, exMode2, passedMode2Anon);
    assertThat(passedMode2Anon).isFalse();
    assertThat(exMode2.getResponse().getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    assertThat(exMode2.getResponse().getBodyAsString().block()).isEmpty();

    // Modo 1 CON token válido de DONANTE: igual bloqueado con 404 cuerpo vacío por EdgeSecurityFilter
    JwtPreCheckFilter realMode1Filter = clonarEnModo1();
    AtomicBoolean passedMode1Auth = new AtomicBoolean(false);
    MockServerWebExchange exMode1Auth = MockServerWebExchange.from(
        MockServerHttpRequest.get("/api/donaciones/actuator/prometheus")
            .header(HttpHeaders.AUTHORIZATION, "Bearer " + firmarTokenDonante())
            .build()
    );
    ejecutarPipeline(realEdgeSecurityFilter, realMode1Filter, exMode1Auth, passedMode1Auth);
    assertThat(passedMode1Auth).isFalse();
    assertThat(exMode1Auth.getResponse().getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    assertThat(exMode1Auth.getResponse().getBodyAsString().block()).isEmpty();

    // El /actuator/health propio del Gateway NO está bloqueado
    AtomicBoolean passedGatewayHealth = new AtomicBoolean(false);
    MockServerWebExchange exGatewayHealth = MockServerWebExchange.from(
        MockServerHttpRequest.get("/actuator/health").build()
    );
    ejecutarPipeline(realEdgeSecurityFilter, realMode1Filter, exGatewayHealth, passedGatewayHealth);
    assertThat(passedGatewayHealth).isTrue();
  }

  @Test
  void verificar2_traversalBloqueadoCon400EnAmbosModos_yAnaPercent2ePerezNoSeBloquea() {
    List<String> traversalUris = List.of(
        "http://localhost:8090/api/donaciones/necesidades/../donaciones",
        "http://localhost:8090/api/donaciones/necesidades/./donaciones",
        "http://localhost:8090/api/donaciones/necesidades/%2e%2e/donaciones",
        "http://localhost:8090/api/donaciones/necesidades/%2E%2E/donaciones",
        "http://localhost:8090/api/donaciones/necesidades/..;x=1/donaciones",
        "http://localhost:8090/api/donaciones/necesidades/%5c../donaciones",
        "http://localhost:8090/api/donaciones/necesidades/foo%2fbar"
    );

    // En Modo 2 sin token: TODAS las variantes de traversal devuelven 400 (cuerpo vacío)
    for (String uri : traversalUris) {
      AtomicBoolean passed = new AtomicBoolean(false);
      MockServerWebExchange ex = MockServerWebExchange.from(
          MockServerHttpRequest.method(HttpMethod.GET, URI.create(uri)).build()
      );
      ejecutarPipeline(realEdgeSecurityFilter, realMode2Filter, ex, passed);
      assertThat(passed).as("URI %s debe rechazarse en el borde", uri).isFalse();
      assertThat(ex.getResponse().getStatusCode()).as("URI %s debe dar 400", uri).isEqualTo(HttpStatus.BAD_REQUEST);
      assertThat(ex.getResponse().getBodyAsString().block()).isEmpty();
    }

    // Incluso CON token válido: el traversal se rechaza con 400 en el borde antes de llegar al microservicio
    AtomicBoolean passedWithToken = new AtomicBoolean(false);
    MockServerWebExchange exWithToken = MockServerWebExchange.from(
        MockServerHttpRequest.method(HttpMethod.GET, URI.create("http://localhost:8090/api/donaciones/necesidades/../donaciones"))
            .header(HttpHeaders.AUTHORIZATION, "Bearer " + firmarTokenDonante())
            .build()
    );
    ejecutarPipeline(realEdgeSecurityFilter, realMode2Filter, exWithToken, passedWithToken);
    assertThat(passedWithToken).isFalse();
    assertThat(exWithToken.getResponse().getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);

    // Segmento legítimo con punto codificado ("ana%2eperez" -> "ana.perez") NO se bloquea
    AtomicBoolean passedAnaPerez = new AtomicBoolean(false);
    MockServerWebExchange exAnaPerez = MockServerWebExchange.from(
        MockServerHttpRequest.method(HttpMethod.GET, URI.create("http://localhost:8090/api/donaciones/categorias/ana%2eperez")).build()
    );
    ejecutarPipeline(realEdgeSecurityFilter, clonarEnModo1(), exAnaPerez, passedAnaPerez);
    assertThat(passedAnaPerez).isTrue();
    assertThat(exAnaPerez.getResponse().getStatusCode()).isNull();
  }

  @Test
  void verificar3_logisticaCallbackEnModo1PermitePostRutasCallbackYRechazaCallbacks() {
    JwtPreCheckFilter realMode1Filter = clonarEnModo1();

    // POST /api/logistica/rutas/callback -> permitido en Modo 1 (webhook autenticado por HMAC X-Signature)
    AtomicBoolean passedRutasCallback = new AtomicBoolean(false);
    MockServerWebExchange exRutas = MockServerWebExchange.from(
        MockServerHttpRequest.post("/api/logistica/rutas/callback").build()
    );
    ejecutarPipeline(realEdgeSecurityFilter, realMode1Filter, exRutas, passedRutasCallback);
    assertThat(passedRutasCallback).isTrue();
    assertThat(exRutas.getResponse().getStatusCode()).isNull();

    // GET /api/logistica/rutas/callback -> 401 en Modo 1 (solo POST es público)
    AtomicBoolean passedGetRutasCallback = new AtomicBoolean(false);
    MockServerWebExchange exGetRutas = MockServerWebExchange.from(
        MockServerHttpRequest.get("/api/logistica/rutas/callback").build()
    );
    ejecutarPipeline(realEdgeSecurityFilter, realMode1Filter, exGetRutas, passedGetRutasCallback);
    assertThat(passedGetRutasCallback).isFalse();
    assertThat(exGetRutas.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);

    // GET /api/logistica/callbacks -> 401 en Modo 1
    AtomicBoolean passedCallbacks = new AtomicBoolean(false);
    MockServerWebExchange exCallbacks = MockServerWebExchange.from(
        MockServerHttpRequest.get("/api/logistica/callbacks").build()
    );
    ejecutarPipeline(realEdgeSecurityFilter, realMode1Filter, exCallbacks, passedCallbacks);
    assertThat(passedCallbacks).isFalse();
    assertThat(exCallbacks.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
  }

  @Test
  void verificar4_ordenRealAlgNoneYClaimsMalTipados() {
    // Orden relativo real entre los 3 beans Spring: RateLimiter (+10) < EdgeSecurity (+15) < JwtPreCheck (+20)
    assertThat(realEdgeSecurityFilter.getOrder()).isGreaterThan(realRateLimiter.getOrder());
    assertThat(realMode2Filter.getOrder()).isGreaterThan(realEdgeSecurityFilter.getOrder());

    // alg: none -> 401 (no 500)
    String algNoneHeader = Base64.getUrlEncoder().withoutPadding()
        .encodeToString("{\"alg\":\"none\",\"typ\":\"JWT\"}".getBytes(StandardCharsets.UTF_8));
    String algNonePayload = Base64.getUrlEncoder().withoutPadding()
        .encodeToString("{\"sub\":\"ph1\",\"userId\":2,\"rol\":\"ADMIN\"}".getBytes(StandardCharsets.UTF_8));
    String algNoneToken = algNoneHeader + "." + algNonePayload + ".";
    assertRechazado401(realMode2Filter, algNoneToken);

    // type no-String (entero 123) -> RequiredTypeException -> 401 (no 500)
    String badTypeToken = Jwts.builder()
        .setSubject("ph1")
        .claim("type", 123)
        .claim("userId", 2L)
        .setExpiration(new Date(System.currentTimeMillis() + 60_000L))
        .signWith(Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8)), SignatureAlgorithm.HS256)
        .compact();
    assertRechazado401(realMode2Filter, badTypeToken);

    // userId no numérico ("dos") -> RequiredTypeException -> 401 (no 500)
    String badUserIdToken = Jwts.builder()
        .setSubject("ph1")
        .claim("userId", "dos")
        .setExpiration(new Date(System.currentTimeMillis() + 60_000L))
        .signWith(Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8)), SignatureAlgorithm.HS256)
        .compact();
    assertRechazado401(realMode2Filter, badUserIdToken);
  }

  private void ejecutarPipeline(
      EdgeSecurityFilter edgeFilter,
      JwtPreCheckFilter jwtFilter,
      MockServerWebExchange exchange,
      AtomicBoolean downstreamCalled) {
    edgeFilter.filter(exchange, ex ->
        jwtFilter.filter(ex, ex2 -> {
          downstreamCalled.set(true);
          return Mono.empty();
        })
    ).block();
  }

  private JwtPreCheckFilter clonarEnModo1() {
    JwtGatewayProperties propsModo1 = new JwtGatewayProperties();
    propsModo1.setEnabled(yamlProperties.isEnabled());
    propsModo1.setRequireAuthByDefault(true);
    propsModo1.setSkipValidationPaths(yamlProperties.getSkipValidationPaths());
    propsModo1.setPublicRoutes(yamlProperties.getPublicRoutes());
    JwtPreCheckFilter filter = new JwtPreCheckFilter(propsModo1, SECRET);
    filter.init();
    return filter;
  }

  private String firmarTokenDonante() {
    return Jwts.builder()
        .setSubject("ph1")
        .setIssuer("autenticacion-service")
        .claim("userId", 2L)
        .claim("rol", "DONANTE")
        .claim("permisos", List.of("VER_DONACION"))
        .setIssuedAt(new Date())
        .setExpiration(new Date(System.currentTimeMillis() + 60_000L))
        .signWith(Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8)), SignatureAlgorithm.HS256)
        .compact();
  }

  private void assertRechazado401(JwtPreCheckFilter filter, String token) {
    AtomicBoolean called = new AtomicBoolean(false);
    MockServerWebExchange ex = MockServerWebExchange.from(
        MockServerHttpRequest.get("/api/donaciones/donaciones")
            .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
            .build()
    );
    ejecutarPipeline(realEdgeSecurityFilter, filter, ex, called);
    assertThat(called).isFalse();
    assertThat(ex.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    assertThat(ex.getResponse().getBodyAsString().block()).isEmpty();
  }
}
