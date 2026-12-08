package ar.edu.utn.frba.ddsi.donaciones.dto.donacion;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.util.Set;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class DonacionUpdateRequestValidationTest {

  private static ValidatorFactory factory;
  private static Validator validator;

  @BeforeAll
  static void setUpValidator() {
    factory = Validation.buildDefaultValidatorFactory();
    validator = factory.getValidator();
  }

  @AfterAll
  static void tearDownValidator() {
    if (factory != null) {
      factory.close();
    }
  }

  @ParameterizedTest
  @ValueSource(strings = {
      "entregas/550e8400-e29b-41d4-a716-446655440000.jpg",
      "bienes/foto_1.webp",
      "/images/cards/abrigos.jpeg",
      "/uploads/bienes/arroz.png"
  })
  void aceptaRutasYClavesRelativasValidas(String urlFoto) {
    DonacionUpdateRequest request = new DonacionUpdateRequest(null, null, urlFoto);

    Set<ConstraintViolation<DonacionUpdateRequest>> violations = validator.validate(request);

    assertTrue(violations.isEmpty(), () -> "No debería tener errores para " + urlFoto + ": " + violations);
  }

  @ParameterizedTest
  @ValueSource(strings = {
      "//evil.com/x.png",
      "/\\evil.com/x.png",
      "/\t/evil.com/x.png",
      "/a/../b",
      "bienes/..",
      "bienes/../secreto.png",
      "http://evil.com/x.png",
      "https://evil.com/x.png",
      "javascript:alert(1)",
      "data:image/png;base64,AAAA",
      "uuid.jpg"
  })
  void rechazaValoresInvalidosOProhibidos(String urlFoto) {
    DonacionUpdateRequest request = new DonacionUpdateRequest(null, null, urlFoto);

    Set<ConstraintViolation<DonacionUpdateRequest>> violations = validator.validate(request);

    assertFalse(violations.isEmpty(), () -> "Debería rechazar: " + urlFoto);
    assertTrue(
        violations.stream().anyMatch(v -> "urlFoto".equals(v.getPropertyPath().toString())),
        () -> "El error debería recaer en urlFoto para " + urlFoto + ": " + violations
    );
  }

  @Test
  void rechazaUrlFotoMayorA100Caracteres() {
    String larga = "entregas/" + "a".repeat(90) + ".jpg";
    DonacionUpdateRequest request = new DonacionUpdateRequest(null, null, larga);

    Set<ConstraintViolation<DonacionUpdateRequest>> violations = validator.validate(request);

    assertTrue(violations.stream().anyMatch(v -> "urlFoto".equals(v.getPropertyPath().toString())));
  }

  @Test
  void itemBienDtoRechazaUrlFotoMayorA100Caracteres() {
    String larga = "https://imgur.com/" + "a".repeat(90) + ".jpg";
    ItemBienDTO item = new ItemBienDTO(
        "Sillas", 2, 1L, 10.0, 10.0, 10.0, 5.0, null, "Bueno", larga, "Foto"
    );

    Set<ConstraintViolation<ItemBienDTO>> violations = validator.validate(item);

    assertTrue(violations.stream().anyMatch(v -> "urlFoto".equals(v.getPropertyPath().toString())));
  }

  @Test
  void itemBienDtoPermiteUrlExternaMenorA100CaracteresPorCompatibilidad() {
    ItemBienDTO item = new ItemBienDTO(
        "Sillas", 2, 1L, 10.0, 10.0, 10.0, 5.0, null, "Bueno", "https://imgur.com/ejemplo_sillas.jpg", "Foto"
    );

    Set<ConstraintViolation<ItemBienDTO>> violations = validator.validate(item);

    assertTrue(violations.isEmpty(), () -> "No debería fallar por compatibilidad con colecciones: " + violations);
  }
}
