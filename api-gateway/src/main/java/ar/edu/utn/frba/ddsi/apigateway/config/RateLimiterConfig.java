package ar.edu.utn.frba.ddsi.apigateway.config;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.ConsumptionProbe;
import jakarta.annotation.PostConstruct;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Configuration
public class RateLimiterConfig implements GlobalFilter, Ordered {

    @Value("${gateway.rate-limiter.enabled:true}")
    private boolean enabled;

    @Value("${gateway.rate-limiter.replenish-rate:50}")
    private long replenishRate;

    @Value("${gateway.rate-limiter.burst-capacity:100}")
    private long burstCapacity;

    @Value("${gateway.rate-limiter.cache-expire-minutes:15}")
    private long cacheExpireMinutes;

    @Value("${gateway.rate-limiter.cache-max-size:10000}")
    private long cacheMaxSize;

    @Value("${gateway.rate-limiter.trust-forwarded-header:false}")
    private boolean trustForwardedHeader;

    private Cache<String, Bucket> bucketCache;

    @PostConstruct
    public void initCache() {
        this.bucketCache = Caffeine.newBuilder()
                .expireAfterAccess(Duration.ofMinutes(Math.max(1L, cacheExpireMinutes)))
                .maximumSize(Math.max(100L, cacheMaxSize))
                .build();
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE + 10;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        if (!enabled) {
            return chain.filter(exchange);
        }

        String path = exchange.getRequest().getURI().getPath();
        if (path != null && path.startsWith("/actuator")) {
            return chain.filter(exchange);
        }

        String clientKey = resolveClientIp(exchange.getRequest());
        Bucket bucket = bucketCache.get(clientKey, this::createNewBucket);
        ConsumptionProbe probe = bucket.tryConsumeAndReturnRemaining(1);

        if (probe.isConsumed()) {
            exchange.getResponse().getHeaders().set(
                    "X-RateLimit-Remaining",
                    String.valueOf(probe.getRemainingTokens())
            );
            return chain.filter(exchange);
        }

        long waitForRefillSeconds = Math.max(
                1L,
                (long) Math.ceil(probe.getNanosToWaitForRefill() / 1_000_000_000.0)
        );

        exchange.getResponse().setStatusCode(HttpStatus.TOO_MANY_REQUESTS);
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
        exchange.getResponse().getHeaders().set("X-RateLimit-Remaining", "0");
        exchange.getResponse().getHeaders().set("Retry-After", String.valueOf(waitForRefillSeconds));

        String jsonBody = String.format(
                "{\"status\":429,\"error\":\"Too Many Requests\","
                        + "\"message\":\"Superaste el límite de solicitudes permitidas. Probá de nuevo en %d segundos.\","
                        + "\"retryAfterSeconds\":%d}",
                waitForRefillSeconds,
                waitForRefillSeconds
        );
        byte[] bytes = jsonBody.getBytes(StandardCharsets.UTF_8);
        DataBuffer buffer = exchange.getResponse().bufferFactory().wrap(bytes);
        return exchange.getResponse().writeWith(Mono.just(buffer));
    }

    private Bucket createNewBucket(String key) {
        Bandwidth limit = Bandwidth.builder()
                .capacity(Math.max(1L, burstCapacity))
                .refillGreedy(Math.max(1L, replenishRate), Duration.ofSeconds(1))
                .build();
        return Bucket.builder()
                .addLimit(limit)
                .build();
    }

    /**
     * Resuelve la IP del cliente usando remoteAddress como fuente principal.
     * Solo acepta X-Forwarded-For cuando trustForwardedHeader está explícitamente activo
     * (es decir, cuando el Gateway corre detrás de un proxy inverso de confianza que sobrescribe el header).
     */
    String resolveClientIp(ServerHttpRequest request) {
        if (trustForwardedHeader) {
            String forwardedFor = request.getHeaders().getFirst("X-Forwarded-For");
            if (forwardedFor != null && !forwardedFor.isBlank()) {
                int commaIndex = forwardedFor.indexOf(',');
                String firstIp = (commaIndex > 0 ? forwardedFor.substring(0, commaIndex) : forwardedFor).trim();
                if (!firstIp.isEmpty()) {
                    return firstIp;
                }
            }
        }

        InetSocketAddress remoteAddress = request.getRemoteAddress();
        if (remoteAddress != null && remoteAddress.getAddress() != null) {
            return remoteAddress.getAddress().getHostAddress();
        }
        return "anonymous";
    }
}
