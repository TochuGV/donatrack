package ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.personaDonante;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record MedioContactoDTO(
    @NotBlank(message = "Se debe especificar el tipo de medio de contacto")
    @Pattern(regexp = "^(WHATSAPP|CORREO|SMS)$",
      message = "El tipo de medio de contacto enviado no es válido")
    String tipo,
    @NotBlank(message = "Se debe especificar el valor del medio de contacto")
    String valor
) {
  private static final java.util.regex.Pattern EMAIL_PATTERN =
      java.util.regex.Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
  private static final java.util.regex.Pattern PHONE_PATTERN =
      java.util.regex.Pattern.compile("^[+]?[0-9\\s()-]{6,20}$");

  @JsonIgnore
  @AssertTrue(message = "Ingresá un correo electrónico válido (ej: contacto@comedor.org)")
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
  @AssertTrue(message = "Ingresá un número de teléfono o WhatsApp válido de entre 6 y 20 dígitos (ej: 11 4455-6677)")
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
