package ar.edu.utn.frba.ddsi.frontend.storage.config;

import com.azure.core.http.rest.Response;
import com.azure.core.util.Context;
import com.azure.storage.blob.BlobContainerClient;
import com.azure.storage.blob.BlobServiceClient;
import com.azure.storage.blob.BlobServiceClientBuilder;
import com.azure.storage.blob.models.BlobContainerAccessPolicies;
import com.azure.storage.blob.models.BlobStorageException;
import com.azure.storage.blob.models.PublicAccessType;
import com.azure.storage.blob.options.BlobContainerCreateOptions;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
@ConditionalOnProperty(name = "app.storage.provider", havingValue = "azure")
public class AzureStorageConfig {

  @Bean
  public BlobContainerClient blobContainerClient(StorageProperties storageProperties) {
    StorageProperties.Azure azureProps = storageProperties.getAzure();
    String connString = azureProps != null ? azureProps.getConnectionString() : null;
    if (connString == null || connString.isBlank()) {
      throw new IllegalStateException("Falta configurar AZURE_STORAGE_CONNECTION_STRING cuando app.storage.provider=azure");
    }

    String containerName = (azureProps.getContainerName() != null && !azureProps.getContainerName().isBlank())
        ? azureProps.getContainerName().trim()
        : "donatrack";

    BlobServiceClient serviceClient = new BlobServiceClientBuilder()
        .connectionString(connString)
        .buildClient();

    BlobContainerClient containerClient = serviceClient.getBlobContainerClient(containerName);

    if (azureProps.isPublicAccessBlob()) {
      try {
        BlobContainerCreateOptions options = new BlobContainerCreateOptions()
            .setPublicAccessType(PublicAccessType.BLOB);
        Response<Boolean> response = containerClient.createIfNotExistsWithResponse(options, null, Context.NONE);
        boolean creado = Boolean.TRUE.equals(response.getValue());
        if (creado) {
          log.info("Contenedor Azure Blob Storage creado con acceso público BLOB | container={}", containerName);
        } else {
          log.warn("Contenedor Azure Blob Storage ya existía; no se modificó su política de acceso y no se garantiza que tenga acceso público BLOB habilitado | container={}",
              containerName);
        }
      } catch (BlobStorageException e) {
        log.warn("No se pudo crear el contenedor con acceso público BLOB (posible restricción de la cuenta Azure: status={} code={}). Se intentará crear como contenedor privado | container={}",
            e.getStatusCode(), e.getErrorCode(), containerName);
        boolean creadoPrivado = containerClient.createIfNotExists();
        if (creadoPrivado) {
          log.info("Contenedor Azure Blob Storage creado como contenedor privado | container={}", containerName);
        } else {
          log.warn("Contenedor Azure Blob Storage ya existía tras el fallback; su nivel de acceso actual no fue modificado | container={}",
              containerName);
        }
      }
      verificarAccesoPublicoBlob(containerClient, containerName);
    } else {
      boolean creado = containerClient.createIfNotExists();
      if (creado) {
        log.info("Contenedor Azure Blob Storage creado con acceso privado | container={}", containerName);
      } else {
        log.info("Contenedor Azure Blob Storage ya existía; no se modificó su nivel de acceso | container={}", containerName);
      }
    }

    return containerClient;
  }

  void verificarAccesoPublicoBlob(BlobContainerClient containerClient, String containerName) {
    try {
      BlobContainerAccessPolicies policy = containerClient.getAccessPolicy();
      PublicAccessType accesoReal = policy != null ? policy.getBlobAccessType() : null;
      if (accesoReal != PublicAccessType.BLOB && accesoReal != PublicAccessType.CONTAINER) {
        log.error(
            "El contenedor Azure Blob Storage '{}' tiene acceso efectivo '{}' (se esperaba BLOB). "
                + "Las imágenes públicas de la landing y el mapa de entregas van a fallar hasta habilitar acceso público a blobs.",
            containerName,
            accesoReal != null ? accesoReal : "PRIVATE"
        );
      } else {
        log.info("Acceso público verificado en Azure Blob Storage | container={} accessType={}", containerName, accesoReal);
      }
    } catch (BlobStorageException e) {
      log.error(
          "No se pudo verificar la política de acceso (ACL) del contenedor Azure Blob Storage '{}' (status={} code={}). "
              + "Revisá los permisos del connection string y el acceso público de la cuenta; las imágenes públicas podrían fallar.",
          containerName, e.getStatusCode(), e.getErrorCode()
      );
    }
  }
}
