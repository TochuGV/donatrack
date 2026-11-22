package ar.edu.utn.frba.ddsi.apigateway.config;

import java.util.ArrayList;
import java.util.List;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "gateway.jwt")
@Data
public class JwtGatewayProperties {

  private boolean enabled = true;

  /**
   * Modo 2 (false, default): valida el JWT solo si viene header "Authorization: Bearer ...";
   * si no viene, deja pasar al microservicio para que decida.
   * Modo 1 (true): exige "Authorization: Bearer ..." válido en toda ruta que no esté en publicRoutes.
   */
  private boolean requireAuthByDefault = false;

  /**
   * Rutas donde no se valida el header Authorization aunque venga presente
   * (alineado con autenticacion-service JwtAuthenticationFilter.shouldNotFilter).
   */
  private List<String> skipValidationPaths = new ArrayList<>(List.of(
      "/api/auth/auth",
      "/api/auth/auth/refresh"
  ));

  /**
   * Whitelist de rutas públicas (utilizada únicamente cuando requireAuthByDefault=true).
   */
  private List<PublicRoute> publicRoutes = new ArrayList<>();

  @Data
  public static class PublicRoute {
    private String method;
    private String path;

    public PublicRoute() {}

    public PublicRoute(String method, String path) {
      this.method = method;
      this.path = path;
    }
  }
}
