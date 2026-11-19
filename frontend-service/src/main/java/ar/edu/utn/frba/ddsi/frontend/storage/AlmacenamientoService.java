package ar.edu.utn.frba.ddsi.frontend.storage;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Slf4j
@Service
public class AlmacenamientoService {

  private final Path rootLocation;

  public AlmacenamientoService(@Value("${app.storage.location}") String storageLocation) {
    this.rootLocation = Paths.get(storageLocation);
  }

  public String guardarImagen(MultipartFile archivo) {
    if (archivo == null || archivo.isEmpty()) {
      return null;
    }

    try {
      // La carpeta existe?
      if (!Files.exists(rootLocation)) { Files.createDirectories(rootLocation); }

      String nombreOriginal = archivo.getOriginalFilename();
      String extension = nombreOriginal != null && nombreOriginal.contains(".")
        ? nombreOriginal.substring(nombreOriginal.lastIndexOf("."))
        : ".jpg";

      String nombreSeguro = UUID.randomUUID().toString() + extension;
      Path rutaDestino = this.rootLocation.resolve(nombreSeguro);

      Files.copy(archivo.getInputStream(), rutaDestino, StandardCopyOption.REPLACE_EXISTING);
      log.info("Imagen almacenada | archivo={} ruta={}", nombreSeguro, rutaDestino);

      return nombreSeguro;

    } catch (IOException e) {
      log.error("Error almacenando imagen | nombreOriginal={} mensaje={}",
        archivo.getOriginalFilename(), e.getMessage(), e);
      throw new RuntimeException("No se pudo almacenar la imagen de perfil.");
    }
  }
}