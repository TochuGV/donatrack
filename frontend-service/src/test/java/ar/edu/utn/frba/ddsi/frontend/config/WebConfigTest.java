package ar.edu.utn.frba.ddsi.frontend.config;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import ar.edu.utn.frba.ddsi.frontend.storage.config.StorageProperties;
import ar.edu.utn.frba.ddsi.frontend.utils.ImagenesUrl;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class WebConfigTest {

  @AfterEach
  void tearDown() {
    ImagenesUrl.configurarPublicBaseUrl("/uploads");
  }

  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = {"   ", "/uploads", "/uploads/", " /uploads/ "})
  void fallaAlArrancarSiProviderEsAzureYBaseEsVaciaOUploads(String publicBaseUrl) {
    StorageProperties props = new StorageProperties();
    props.setProvider("azure");
    props.setPublicBaseUrl(publicBaseUrl);

    WebConfig config = new WebConfig(props);

    assertThrows(IllegalStateException.class, config::init);
  }

  @Test
  void permiteBaseRelativaDistintaDeUploadsConProviderAzure() {
    StorageProperties props = new StorageProperties();
    props.setProvider("azure");
    props.setPublicBaseUrl("/blobs/");

    WebConfig config = new WebConfig(props);

    assertDoesNotThrow(config::init);
    assertEquals("/blobs", ImagenesUrl.obtenerPublicBaseUrl());
  }

  @ParameterizedTest
  @ValueSource(strings = {
      "http://localhost:10000/devstoreaccount1/donatrack",
      "https://donatrackprod.blob.core.windows.net/donatrack/"
  })
  void permiteUrlAbsolutaConProviderAzure(String publicBaseUrl) {
    StorageProperties props = new StorageProperties();
    props.setProvider("azure");
    props.setPublicBaseUrl(publicBaseUrl);

    WebConfig config = new WebConfig(props);

    assertDoesNotThrow(config::init);
  }

  @Test
  void permiteUploadsYNullConProviderLocal() {
    StorageProperties propsUploads = new StorageProperties();
    propsUploads.setProvider("local");
    propsUploads.setPublicBaseUrl("/uploads");

    assertDoesNotThrow(() -> new WebConfig(propsUploads).init());
    assertEquals("/uploads", ImagenesUrl.obtenerPublicBaseUrl());

    StorageProperties propsNull = new StorageProperties();
    propsNull.setProvider("local");
    propsNull.setPublicBaseUrl(null);

    assertDoesNotThrow(() -> new WebConfig(propsNull).init());
    assertEquals("/uploads", ImagenesUrl.obtenerPublicBaseUrl());
  }
}
