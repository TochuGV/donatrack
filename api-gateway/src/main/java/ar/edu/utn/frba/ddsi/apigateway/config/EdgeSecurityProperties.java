package ar.edu.utn.frba.ddsi.apigateway.config;

import java.util.ArrayList;
import java.util.List;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "gateway.edge")
@Data
public class EdgeSecurityProperties {

  private boolean enabled = true;

  /**
   * Rutas internas que el Gateway bloquea en el borde con 404 (cuerpo vacío)
   * independientemente del modo JWT o de si el request trae token válido.
   */
  private List<String> blockedPaths = new ArrayList<>(List.of(
      "/api/*/actuator/**"
  ));
}
