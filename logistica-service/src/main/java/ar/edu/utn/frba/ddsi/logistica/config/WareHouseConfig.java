package ar.edu.utn.frba.ddsi.logistica.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "deposito")
public class WareHouseConfig {
  private Double latitud;
  private Double longitud;
  private String calle;
}
