package ar.edu.utn.frba.ddsi.donaciones.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "rest-incentivos")
@Data
public class RestIncentivosProperties {
  private String baseUrl;
}
