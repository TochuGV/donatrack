package ar.edu.utn.frba.ddsi.frontend.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ImagenesUrlTest {

  @BeforeEach
  void setUp() {
    ImagenesUrl.configurarPublicBaseUrl("/uploads");
  }

  @AfterEach
  void tearDown() {
    ImagenesUrl.configurarPublicBaseUrl("/uploads");
  }

  @Test
  void normalizaClaveRelativaYEsIdempotenteConBaseLocal() {
    String normalizada = ImagenesUrl.normalizar("bienes/uuid-123.png");
    assertEquals("/uploads/bienes/uuid-123.png", normalizada);
    assertEquals(normalizada, ImagenesUrl.normalizar(normalizada));
  }

  @Test
  void normalizaClaveRelativaYEsIdempotenteConAzuriteHttp() {
    ImagenesUrl.configurarPublicBaseUrl("http://localhost:10000/devstoreaccount1/donatrack");

    String normalizada = ImagenesUrl.normalizar("entregas/abc-123.webp");
    assertEquals("http://localhost:10000/devstoreaccount1/donatrack/entregas/abc-123.webp", normalizada);
    assertEquals(normalizada, ImagenesUrl.normalizar(normalizada));
  }

  @Test
  void normalizaClaveRelativaYEsIdempotenteConAzureHttps() {
    ImagenesUrl.configurarPublicBaseUrl("https://donatrackprod.blob.core.windows.net/donatrack/");

    String normalizada = ImagenesUrl.normalizar("bienes/foto.jpg");
    assertEquals("https://donatrackprod.blob.core.windows.net/donatrack/bienes/foto.jpg", normalizada);
    assertEquals(normalizada, ImagenesUrl.normalizar(normalizada));
  }

  @Test
  void toleraUuidLegacyDeUnSoloSegmento() {
    String normalizada = ImagenesUrl.normalizar("uuid.jpg");
    assertEquals("/uploads/uuid.jpg", normalizada);
    assertEquals(normalizada, ImagenesUrl.normalizar(normalizada));
  }

  @Test
  void aceptaPathRelativoAlOrigenYUrlHttpsValida() {
    assertEquals("/images/cards/abrigos.jpeg", ImagenesUrl.normalizar("/images/cards/abrigos.jpeg"));
    assertEquals(
        "https://donatrackprod.blob.core.windows.net/donatrack/bienes/1.png",
        ImagenesUrl.normalizar("https://donatrackprod.blob.core.windows.net/donatrack/bienes/1.png")
    );
  }

  @Test
  void devuelveNullParaNullOBlanco() {
    assertNull(ImagenesUrl.normalizar(null));
    assertNull(ImagenesUrl.normalizar(""));
    assertNull(ImagenesUrl.normalizar("   \t  "));
  }

  @ParameterizedTest
  @ValueSource(strings = {
      "//evil.com/x.png",
      "/\\evil.com/x.png",
      "/\t/evil.com/x.png",
      "javascript:alert(1)",
      "JAVASCRIPT:alert(1)",
      "data:image/png;base64,AAAA",
      "http://evil.com/x.png",
      "/a/../b",
      "bienes/../secreto.png",
      "bienes/..",
      "..",
      ".",
      "/uploads//evil.png",
      "https://evil.com/a/../b",
      "https://evil.com/a\\b"
  })
  void rechazaEntradasFueraDeWhitelist(String entradaInvalida) {
    assertNull(ImagenesUrl.normalizar(entradaInvalida), () -> "Debería rechazar: " + entradaInvalida);
  }

  @Test
  void rechazaTraversalDespuesDelPrefijoPublicBaseUrl() {
    ImagenesUrl.configurarPublicBaseUrl("http://localhost:10000/devstoreaccount1/donatrack");

    assertNull(ImagenesUrl.normalizar("http://localhost:10000/devstoreaccount1/donatrack/../otro/x.png"));
    assertNull(ImagenesUrl.normalizar("http://localhost:10000/devstoreaccount1/donatrack//evil.png"));
  }
}
