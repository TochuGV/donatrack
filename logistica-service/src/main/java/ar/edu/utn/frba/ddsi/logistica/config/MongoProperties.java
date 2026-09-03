package ar.edu.utn.frba.ddsi.logistica.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix="mongodb")
@Data
public class MongoProperties {
  private String uri;
  private String database;
}
