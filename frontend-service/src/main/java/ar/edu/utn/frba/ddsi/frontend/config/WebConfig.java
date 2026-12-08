package ar.edu.utn.frba.ddsi.frontend.config;

import ar.edu.utn.frba.ddsi.frontend.storage.config.StorageProperties;
import ar.edu.utn.frba.ddsi.frontend.utils.ImagenesUrl;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Paths;

@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {

  private final StorageProperties storageProperties;

  @PostConstruct
  public void init() {
    String provider = storageProperties.getProvider();
    String publicBaseUrl = storageProperties.getPublicBaseUrl();
    String normalizada = limpiarBaseUrl(publicBaseUrl);

    if (provider != null && "azure".equalsIgnoreCase(provider.trim())
        && (normalizada == null || "/uploads".equalsIgnoreCase(normalizada))) {
      throw new IllegalStateException(
          "Configuración inválida: con app.storage.provider=azure tenés que definir "
              + "APP_STORAGE_PUBLIC_BASE_URL (no puede quedar vacío ni en '/uploads').");
    }

    ImagenesUrl.configurarPublicBaseUrl(publicBaseUrl);
  }

  private static String limpiarBaseUrl(String baseUrl) {
    if (baseUrl == null || baseUrl.isBlank()) {
      return null;
    }
    String limpia = baseUrl.trim();
    while (limpia.endsWith("/") && limpia.length() > 1) {
      limpia = limpia.substring(0, limpia.length() - 1);
    }
    return limpia;
  }

  @Override
  public void addResourceHandlers(ResourceHandlerRegistry registry) {
    String provider = storageProperties.getProvider();
    String location = storageProperties.getLocation();

    if ("local".equalsIgnoreCase(provider) && location != null && !location.isBlank()) {
      String absolutePath = Paths.get(location).toAbsolutePath().normalize().toUri().toString();
      if (!absolutePath.endsWith("/")) {
        absolutePath = absolutePath + "/";
      }
      registry.addResourceHandler("/uploads/**")
          .addResourceLocations(absolutePath);
    }
  }
}
