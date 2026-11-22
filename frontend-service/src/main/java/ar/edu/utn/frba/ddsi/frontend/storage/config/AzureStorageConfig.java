package ar.edu.utn.frba.ddsi.frontend.storage.config;

import com.azure.core.util.Context;
import com.azure.storage.blob.BlobContainerClient;
import com.azure.storage.blob.BlobServiceClient;
import com.azure.storage.blob.BlobServiceClientBuilder;
import com.azure.storage.blob.models.BlobStorageException;
import com.azure.storage.blob.models.PublicAccessType;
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
        containerClient.createIfNotExistsWithResponse(null, PublicAccessType.BLOB, Context.NONE);
        log.info("Contenedor Azure Blob Storage inicializado con acceso público BLOB | container={}", containerName);
      } catch (BlobStorageException e) {
        log.warn("No se pudo crear el contenedor con acceso público BLOB (posible restricción de la cuenta Azure: status={} code={}). Se intentará crear como contenedor privado | container={}",
            e.getStatusCode(), e.getErrorCode(), containerName);
        containerClient.createIfNotExists();
      }
    } else {
      containerClient.createIfNotExists();
      log.info("Contenedor Azure Blob Storage inicializado (acceso privado) | container={}", containerName);
    }

    return containerClient;
  }
}
