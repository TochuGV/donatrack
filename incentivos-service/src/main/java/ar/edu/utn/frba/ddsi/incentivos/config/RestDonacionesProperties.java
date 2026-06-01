package ar.edu.utn.frba.ddsi.incentivos.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "rest-donaciones")
@Data
public class RestDonacionesProperties {
  private String baseUrl;
}
