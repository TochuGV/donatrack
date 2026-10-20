package ar.edu.utn.frba.ddsi.frontend.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Paths;

@Configuration
public class WebConfig implements WebMvcConfigurer {

  @Value("${app.storage.location}")
  private String storageLocation;

  @Override
  public void addResourceHandlers(ResourceHandlerRegistry registry) {
    // Convierte la ruta de tu PC en una ruta absoluta que Spring pueda leer
    String absolutePath = Paths.get(storageLocation).toAbsolutePath().toUri().toString();

    // Todo lo que entre por /uploads/ lo va a buscar al disco duro
    registry.addResourceHandler("/uploads/**")
      .addResourceLocations(absolutePath);
  }
}