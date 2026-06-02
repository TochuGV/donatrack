package ar.edu.utn.frba.ddsi.incentivos.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "rest-n8n")
@Data
public class RestN8nProperties {
  private String baseUrl;
}