package ar.edu.utn.frba.ddsi.frontend.storage.impl;

import ar.edu.utn.frba.ddsi.frontend.storage.AlmacenamientoService;
import ar.edu.utn.frba.ddsi.frontend.storage.CategoriaArchivo;
import ar.edu.utn.frba.ddsi.frontend.storage.ValidacionImagenUtil;
import ar.edu.utn.frba.ddsi.frontend.storage.config.StorageProperties;
import com.azure.core.util.Context;
import com.azure.storage.blob.BlobClient;
import com.azure.storage.blob.BlobContainerClient;
import com.azure.storage.blob.models.BlobHttpHeaders;
import com.azure.storage.blob.options.BlobParallelUploadOptions;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.storage.provider", havingValue = "azure")
public class AzureBlobAlmacenamientoServiceImpl implements AlmacenamientoService {

  private final BlobContainerClient blobContainerClient;
  private final StorageProperties storageProperties;

  @Override
  public String guardarImagen(MultipartFile archivo, CategoriaArchivo categoria) {
    if (archivo == null || archivo.isEmpty()) {
      return null;
    }

    CategoriaArchivo categoriaEfectiva = categoria != null ? categoria : CategoriaArchivo.BIENES;
    ValidacionImagenUtil.ResultadoValidacion validacion = ValidacionImagenUtil.validar(
        archivo, storageProperties.getMaxImageSizeBytes()
    );

    String keyRelativa = categoriaEfectiva.getDirectorio() + "/" + UUID.randomUUID() + validacion.extension();

    try (InputStream inputStream = archivo.getInputStream()) {
      BlobClient blobClient = blobContainerClient.getBlobClient(keyRelativa);

      BlobHttpHeaders headers = new BlobHttpHeaders()
          .setContentType(validacion.contentType())
          .setCacheControl("public, max-age=31536000, immutable")
          .setContentDisposition("inline");

      BlobParallelUploadOptions options = new BlobParallelUploadOptions(inputStream)
          .setHeaders(headers);

      blobClient.uploadWithResponse(options, null, Context.NONE);

      log.info("Imagen almacenada en Azure Blob Storage | container={} key={}",
          blobContainerClient.getBlobContainerName(), keyRelativa);

      return keyRelativa;
    } catch (IOException | RuntimeException e) {
      log.error("Error almacenando imagen en Azure Blob Storage | nombreOriginal={} mensaje={}",
          archivo.getOriginalFilename(), e.getMessage(), e);
      throw new RuntimeException("No se pudo almacenar la imagen en Azure Blob Storage.", e);
    }
  }

  @Override
  public void eliminarImagen(String key) {
    if (key == null || key.isBlank()) {
      return;
    }
    try {
      String cleanKey = key.trim().replace("\\", "/");
      while (cleanKey.startsWith("/")) {
        cleanKey = cleanKey.substring(1);
      }
      if (cleanKey.isBlank()) {
        return;
      }
      boolean eliminado = blobContainerClient.getBlobClient(cleanKey).deleteIfExists();
      if (eliminado) {
        log.info("Imagen eliminada de Azure Blob Storage (rollback/compensación) | container={} key={}",
            blobContainerClient.getBlobContainerName(), cleanKey);
      } else {
        log.debug("Imagen no encontrada al intentar eliminar de Azure Blob Storage | container={} key={}",
            blobContainerClient.getBlobContainerName(), cleanKey);
      }
    } catch (Exception e) {
      log.warn("No se pudo eliminar la imagen de Azure Blob Storage durante la compensación | key={} mensaje={}",
          key, e.getMessage());
    }
  }
}
