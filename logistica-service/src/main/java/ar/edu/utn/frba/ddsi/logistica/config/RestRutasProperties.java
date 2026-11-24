package ar.edu.utn.frba.ddsi.logistica.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "rest-routing")
@Data
public class RestRutasProperties {
  private String baseUrl;
  private String key;
  private String groupName;
  private String callbackUrl;
  private String callbackSecret;
  private boolean callbackEnabled;
}
