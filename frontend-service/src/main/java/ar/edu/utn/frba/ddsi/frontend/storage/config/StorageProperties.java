package ar.edu.utn.frba.ddsi.frontend.storage.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "app.storage")
@Data
public class StorageProperties {
  private String provider = "local";
  private String location = "uploads";
  private String publicBaseUrl = "/uploads";
  private long maxImageSizeBytes = 5L * 1024 * 1024;
  private Azure azure = new Azure();

  @Data
  public static class Azure {
    private String connectionString = "";
    private String containerName = "donatrack";
    private boolean publicAccessBlob = true;
  }
}
