package ar.edu.utn.frba.ddsi.apigateway.config;

import jakarta.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.PathContainer;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.util.pattern.PathPattern;
import org.springframework.web.util.pattern.PathPatternParser;
import reactor.core.publisher.Mono;

@Slf4j
@Component
@RequiredArgsConstructor
public class EdgeSecurityFilter implements GlobalFilter, Ordered {

  private final EdgeSecurityProperties properties;

  private List<PathPattern> compiledBlockedPaths = List.of();

  @PostConstruct
  public void init() {
    PathPatternParser parser = PathPatternParser.defaultInstance;
    if (properties.getBlockedPaths() != null) {
      List<PathPattern> patterns = new ArrayList<>();
      for (String path : properties.getBlockedPaths()) {
        if (path != null && !path.isBlank()) {
          patterns.add(parser.parse(path.trim()));
        }
      }
      this.compiledBlockedPaths = List.copyOf(patterns);
    }

    log.info("EdgeSecurityFilter inicializado | enabled={} blockedPaths={}",
        properties.isEnabled(), compiledBlockedPaths.size());
  }

  @Override
  public int getOrder() {
    // Corre después de RateLimiterConfig (+10) y antes de JwtPreCheckFilter (+20)
    return Ordered.HIGHEST_PRECEDENCE + 15;
  }

  @Override
  public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
    if (!properties.isEnabled()) {
      return chain.filter(exchange);
    }

    PathContainer path = exchange.getRequest().getPath().pathWithinApplication();

    if (contieneSegmentoTraversal(path)) {
      log.warn("Path traversal rechazado en API Gateway | path={}", path.value());
      exchange.getResponse().setStatusCode(HttpStatus.BAD_REQUEST);
      return exchange.getResponse().setComplete();
    }

    if (matchesBlockedPath(path)) {
      log.debug("Ruta interna bloqueada en API Gateway | path={}", path.value());
      exchange.getResponse().setStatusCode(HttpStatus.NOT_FOUND);
      return exchange.getResponse().setComplete();
    }

    return chain.filter(exchange);
  }

  private boolean contieneSegmentoTraversal(PathContainer path) {
    for (PathContainer.Element element : path.elements()) {
      if (element instanceof PathContainer.PathSegment segment) {
        String decoded = segment.valueToMatch();
        if (".".equals(decoded)
            || "..".equals(decoded)
            || decoded.contains("\\")
            || decoded.contains("/")) {
          return true;
        }
      }
    }
    return false;
  }

  private boolean matchesBlockedPath(PathContainer path) {
    for (PathPattern pattern : this.compiledBlockedPaths) {
      if (pattern.matches(path)) {
        return true;
      }
    }
    return false;
  }
}
