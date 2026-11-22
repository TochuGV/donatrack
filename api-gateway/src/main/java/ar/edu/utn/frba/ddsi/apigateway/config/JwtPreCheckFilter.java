package ar.edu.utn.frba.ddsi.apigateway.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.PathContainer;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.util.pattern.PathPattern;
import org.springframework.web.util.pattern.PathPatternParser;
import reactor.core.publisher.Mono;

@Slf4j
@Component
public class JwtPreCheckFilter implements GlobalFilter, Ordered {

  private static final String BEARER_PREFIX = "Bearer ";
  private static final int MIN_SECRET_BYTES = 32;
  private static final String CLAIM_TYPE = "type";
  private static final String CLAIM_USER_ID = "userId";
  private static final String TYPE_REFRESH = "refresh";
  private static final String TYPE_M2M = "m2m";
  private static final String M2M_SUBJECT_PREFIX = "sistema-";

  private final JwtGatewayProperties properties;
  private final String jwtSecret;

  private JwtParser jwtParser;
  private List<PathPattern> skipValidationPatterns = List.of();
  private List<CompiledPublicRoute> compiledPublicRoutes = List.of();

  public JwtPreCheckFilter(
      JwtGatewayProperties properties,
      @Value("${jwt.secret:}") String jwtSecret) {
    this.properties = properties;
    this.jwtSecret = jwtSecret;
  }

  @PostConstruct
  public void init() {
    PathPatternParser parser = PathPatternParser.defaultInstance;

    if (properties.getSkipValidationPaths() != null) {
      List<PathPattern> skipPatterns = new ArrayList<>();
      for (String path : properties.getSkipValidationPaths()) {
        if (path != null && !path.isBlank()) {
          skipPatterns.add(parser.parse(path.trim()));
        }
      }
      this.skipValidationPatterns = List.copyOf(skipPatterns);
    }

    if (properties.getPublicRoutes() != null) {
      List<CompiledPublicRoute> routes = new ArrayList<>();
      for (JwtGatewayProperties.PublicRoute route : properties.getPublicRoutes()) {
        if (route != null && route.getPath() != null && !route.getPath().isBlank()) {
          String method = (route.getMethod() != null && !route.getMethod().isBlank())
              ? route.getMethod().trim().toUpperCase(Locale.ROOT)
              : null;
          routes.add(new CompiledPublicRoute(method, parser.parse(route.getPath().trim())));
        }
      }
      this.compiledPublicRoutes = List.copyOf(routes);
    }

    if (!properties.isEnabled()) {
      log.info("Pre-check JWT en API Gateway deshabilitado por configuración");
      return;
    }

    if (jwtSecret == null || jwtSecret.isBlank()) {
      throw new IllegalStateException(
          "Falta configurar jwt.secret (JWT_SECRET) con gateway.jwt.enabled=true");
    }

    byte[] secretBytes = jwtSecret.getBytes(StandardCharsets.UTF_8);
    if (secretBytes.length < MIN_SECRET_BYTES) {
      throw new IllegalStateException(
          "jwt.secret (JWT_SECRET) debe tener al menos " + MIN_SECRET_BYTES + " bytes UTF-8 para HMAC-SHA256");
    }

    this.jwtParser = Jwts.parserBuilder()
        .setSigningKey(Keys.hmacShaKeyFor(secretBytes))
        .build();

    log.info("Pre-check JWT en API Gateway inicializado | requireAuthByDefault={} publicRoutes={}",
        properties.isRequireAuthByDefault(), compiledPublicRoutes.size());
  }

  @Override
  public int getOrder() {
    // Corre después de CorsWebFilter y RateLimiterConfig (HIGHEST_PRECEDENCE + 10)
    return Ordered.HIGHEST_PRECEDENCE + 20;
  }

  @Override
  public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
    if (!properties.isEnabled()) {
      return chain.filter(exchange);
    }

    HttpMethod method = exchange.getRequest().getMethod();
    if (HttpMethod.OPTIONS.equals(method)) {
      return chain.filter(exchange);
    }

    PathContainer path = exchange.getRequest().getPath().pathWithinApplication();
    boolean hasTraversal = contieneSegmentoTraversal(exchange.getRequest(), path);
    if (!hasTraversal && matchesSkipValidation(path)) {
      return chain.filter(exchange);
    }

    String authHeader = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
    if (authHeader != null && authHeader.startsWith(BEARER_PREFIX)) {
      String token = authHeader.substring(BEARER_PREFIX.length());
      if (!esTokenValido(token, path.value())) {
        return unauthorized(exchange);
      }
      return chain.filter(exchange);
    }

    if (!properties.isRequireAuthByDefault()) {
      return chain.filter(exchange);
    }

    if (!hasTraversal && matchesPublicRoute(method, path)) {
      return chain.filter(exchange);
    }

    log.debug("Solicitud sin token Bearer rechazada en API Gateway | method={} path={}", method, path.value());
    return unauthorized(exchange);
  }

  private boolean esTokenValido(String token, String path) {
    if (token.isBlank()) {
      log.warn("Token Bearer vacío rechazado en API Gateway | path={}", path);
      return false;
    }

    try {
      Claims claims = this.jwtParser.parseClaimsJws(token).getBody();
      String tipoToken = claims.get(CLAIM_TYPE, String.class);

      if (TYPE_REFRESH.equals(tipoToken)) {
        log.warn("Token de refresco rechazado en API Gateway | path={}", path);
        return false;
      }

      if (TYPE_M2M.equals(tipoToken)) {
        String subject = claims.getSubject();
        if (subject == null || !subject.startsWith(M2M_SUBJECT_PREFIX)) {
          log.warn("Token M2M con subject inválido rechazado en API Gateway | path={}", path);
          return false;
        }
        return true;
      }

      Number userId = claims.get(CLAIM_USER_ID, Number.class);
      if (userId == null) {
        log.warn("Token de usuario sin userId rechazado en API Gateway | path={}", path);
        return false;
      }

      return true;
    } catch (JwtException | IllegalArgumentException e) {
      log.warn("Token JWT inválido o vencido rechazado en API Gateway | path={} motivo={}",
          path, e.getClass().getSimpleName());
      return false;
    }
  }

  private boolean contieneSegmentoTraversal(ServerHttpRequest request, PathContainer path) {
    String rawPath = request.getURI().getRawPath();
    if (rawPath != null) {
      String lowerRaw = rawPath.toLowerCase(Locale.ROOT);
      if (lowerRaw.contains("%2e") || lowerRaw.contains("\\") || lowerRaw.contains("%5c")) {
        return true;
      }
    }

    for (PathContainer.Element element : path.elements()) {
      if (element instanceof PathContainer.PathSegment segment) {
        String rawValue = segment.value();
        String matchValue = segment.valueToMatch();
        if ("..".equals(rawValue)
            || ".".equals(rawValue)
            || "..".equals(matchValue)
            || ".".equals(matchValue)
            || rawValue.contains("\\")) {
          return true;
        }
      }
    }
    return false;
  }

  private boolean matchesSkipValidation(PathContainer path) {
    for (PathPattern pattern : this.skipValidationPatterns) {
      if (pattern.matches(path)) {
        return true;
      }
    }
    return false;
  }

  private boolean matchesPublicRoute(HttpMethod method, PathContainer path) {
    String requestMethod = method != null ? method.name() : null;
    for (CompiledPublicRoute route : this.compiledPublicRoutes) {
      if (route.method() != null && !route.method().equals(requestMethod)) {
        continue;
      }
      if (route.pattern().matches(path)) {
        return true;
      }
    }
    return false;
  }

  private Mono<Void> unauthorized(ServerWebExchange exchange) {
    exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
    return exchange.getResponse().setComplete();
  }

  private record CompiledPublicRoute(String method, PathPattern pattern) {}
}
