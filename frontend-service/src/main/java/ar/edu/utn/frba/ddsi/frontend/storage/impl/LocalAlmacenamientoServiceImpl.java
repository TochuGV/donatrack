package ar.edu.utn.frba.ddsi.frontend.storage.impl;

import ar.edu.utn.frba.ddsi.frontend.storage.AlmacenamientoService;
import ar.edu.utn.frba.ddsi.frontend.storage.CategoriaArchivo;
import ar.edu.utn.frba.ddsi.frontend.storage.ValidacionImagenUtil;
import ar.edu.utn.frba.ddsi.frontend.storage.config.StorageProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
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
@ConditionalOnProperty(name = "app.storage.provider", havingValue = "local", matchIfMissing = true)
public class LocalAlmacenamientoServiceImpl implements AlmacenamientoService {

  private final Path rootLocation;
  private final StorageProperties storageProperties;

  public LocalAlmacenamientoServiceImpl(StorageProperties storageProperties) {
    this.storageProperties = storageProperties;
    String configuredLocation = storageProperties.getLocation();
    if (configuredLocation == null || configuredLocation.isBlank()) {
      configuredLocation = "uploads";
    }
    this.rootLocation = Paths.get(configuredLocation).toAbsolutePath().normalize();
  }

  @Override
  public String guardarImagen(MultipartFile archivo, CategoriaArchivo categoria) {
    if (archivo == null || archivo.isEmpty()) {
      return null;
    }

    ValidacionImagenUtil.ResultadoValidacion validacion = ValidacionImagenUtil.validar(
        archivo, storageProperties.getMaxImageSizeBytes()
    );
    CategoriaArchivo categoriaEfectiva = categoria != null ? categoria : CategoriaArchivo.BIENES;

    try {
      String nombreArchivo = UUID.randomUUID() + validacion.extension();
      String keyRelativa = categoriaEfectiva.getDirectorio() + "/" + nombreArchivo;

      Path carpetaCategoria = this.rootLocation.resolve(categoriaEfectiva.getDirectorio()).normalize();
      if (!carpetaCategoria.startsWith(this.rootLocation)) {
        throw new IllegalArgumentException("Directorio de almacenamiento inválido.");
      }
      if (!Files.exists(carpetaCategoria)) {
        Files.createDirectories(carpetaCategoria);
      }

      Path rutaDestino = carpetaCategoria.resolve(nombreArchivo).normalize();
      if (!rutaDestino.startsWith(this.rootLocation)) {
        throw new IllegalArgumentException("Ruta de destino fuera del directorio permitido.");
      }

      Files.copy(archivo.getInputStream(), rutaDestino, StandardCopyOption.REPLACE_EXISTING);
      log.info("Imagen almacenada localmente | key={} ruta={}", keyRelativa, rutaDestino);

      return keyRelativa;

    } catch (IOException e) {
      log.error("Error almacenando imagen localmente | nombreOriginal={} mensaje={}",
          archivo.getOriginalFilename(), e.getMessage(), e);
      throw new RuntimeException("No se pudo almacenar la imagen.");
    }
  }

  @Override
  public void eliminarImagen(String key) {
    if (key == null || key.isBlank()) {
      return;
    }
    try {
      String cleanKey = key.trim().replace("\\", "/");
      if (cleanKey.startsWith("/")) {
        cleanKey = cleanKey.substring(1);
      }
      Path rutaArchivo = this.rootLocation.resolve(cleanKey).normalize();
      if (!rutaArchivo.startsWith(this.rootLocation)) {
        log.warn("Intento de eliminar archivo fuera del directorio raíz bloqueado | key={}", key);
        return;
      }
      boolean eliminado = Files.deleteIfExists(rutaArchivo);
      if (eliminado) {
        log.info("Imagen eliminada (rollback/compensación) | key={}", cleanKey);
      }
    } catch (IOException e) {
      log.warn("No se pudo eliminar la imagen durante la compensación | key={} mensaje={}", key, e.getMessage());
    }
  }
}
