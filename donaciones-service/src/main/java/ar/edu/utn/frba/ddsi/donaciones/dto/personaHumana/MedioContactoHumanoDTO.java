package ar.edu.utn.frba.ddsi.donaciones.dto.personaHumana;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record MedioContactoHumanoDTO(
    @NotBlank(message = "Se debe especificar el tipo de medio de contacto")
    String tipo,
    @NotBlank(message = "Se debe especificar el valor de medio de contacto")
    String valor,
    @NotNull(message = "Se debe indicar si el medio de contacto es preferido o no")
    boolean esPreferido
) {
  private static final java.util.regex.Pattern EMAIL_PATTERN =
      java.util.regex.Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
  private static final java.util.regex.Pattern PHONE_PATTERN =
      java.util.regex.Pattern.compile("^[+]?[0-9\\s()-]{6,20}$");

  @JsonIgnore
  @AssertTrue(message = "El formato del correo electrónico no es válido (ej: contacto@ejemplo.com)")
  public boolean isCorreoValido() {
    if (tipo == null || valor == null || valor.isBlank()) {
      return true;
    }
    if ("CORREO".equalsIgnoreCase(tipo)) {
      return EMAIL_PATTERN.matcher(valor.trim()).matches();
    }
    return true;
  }

  @JsonIgnore
  @AssertTrue(message = "El número de teléfono o WhatsApp debe contener entre 6 y 20 dígitos válidos (ej: 011 4567-8900)")
  public boolean isTelefonoValido() {
    if (tipo == null || valor == null || valor.isBlank()) {
      return true;
    }
    if ("WHATSAPP".equalsIgnoreCase(tipo) || "SMS".equalsIgnoreCase(tipo)) {
      return PHONE_PATTERN.matcher(valor.trim()).matches();
    }
    return true;
  }
}
