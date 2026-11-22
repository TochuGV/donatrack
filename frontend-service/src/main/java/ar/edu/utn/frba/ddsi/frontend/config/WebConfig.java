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
    ImagenesUrl.configurarPublicBaseUrl(storageProperties.getPublicBaseUrl());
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
