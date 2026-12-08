package ar.edu.utn.frba.ddsi.frontend.storage.config;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.azure.storage.blob.BlobContainerClient;
import com.azure.storage.blob.models.BlobContainerAccessPolicies;
import com.azure.storage.blob.models.BlobStorageException;
import com.azure.storage.blob.models.PublicAccessType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;

class AzureStorageConfigTest {

  private AzureStorageConfig config;
  private Logger logger;
  private ListAppender<ILoggingEvent> appender;

  @BeforeEach
  void setUp() {
    config = new AzureStorageConfig();
    logger = (Logger) LoggerFactory.getLogger(AzureStorageConfig.class);
    appender = new ListAppender<>();
    appender.start();
    logger.addAppender(appender);
  }

  @AfterEach
  void tearDown() {
    logger.detachAppender(appender);
  }

  @Test
  void noLogueaErrorCuandoElContenedorTieneAccesoPublicoBlob() {
    BlobContainerClient client = mock(BlobContainerClient.class);
    BlobContainerAccessPolicies policy = mock(BlobContainerAccessPolicies.class);
    when(policy.getBlobAccessType()).thenReturn(PublicAccessType.BLOB);
    when(client.getAccessPolicy()).thenReturn(policy);

    config.verificarAccesoPublicoBlob(client, "donatrack");

    assertFalse(appender.list.stream().anyMatch(e -> e.getLevel() == Level.ERROR));
    assertTrue(appender.list.stream().anyMatch(
        e -> e.getLevel() == Level.INFO && e.getFormattedMessage().contains("Acceso público verificado")));
  }

  @Test
  void logueaErrorCuandoElContenedorEsPrivado() {
    BlobContainerClient client = mock(BlobContainerClient.class);
    BlobContainerAccessPolicies policy = mock(BlobContainerAccessPolicies.class);
    when(policy.getBlobAccessType()).thenReturn(null);
    when(client.getAccessPolicy()).thenReturn(policy);

    config.verificarAccesoPublicoBlob(client, "donatrack");

    assertTrue(appender.list.stream().anyMatch(
        e -> e.getLevel() == Level.ERROR
            && e.getFormattedMessage().contains("donatrack")
            && e.getFormattedMessage().contains("PRIVATE")));
  }

  @Test
  void logueaErrorSinRomperCuandoGetAccessPolicyFalla() {
    BlobContainerClient client = mock(BlobContainerClient.class);
    BlobStorageException ex = mock(BlobStorageException.class);
    when(ex.getStatusCode()).thenReturn(403);
    when(client.getAccessPolicy()).thenThrow(ex);

    config.verificarAccesoPublicoBlob(client, "donatrack");

    assertTrue(appender.list.stream().anyMatch(
        e -> e.getLevel() == Level.ERROR
            && e.getFormattedMessage().contains("No se pudo verificar la política de acceso")
            && e.getFormattedMessage().contains("403")));
  }
}
