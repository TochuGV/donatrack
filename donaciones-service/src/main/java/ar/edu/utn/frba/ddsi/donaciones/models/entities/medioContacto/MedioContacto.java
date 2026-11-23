package ar.edu.utn.frba.ddsi.donaciones.models.entities.medioContacto;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "MedioContacto")
@AllArgsConstructor
public class MedioContacto {
  private static final java.util.regex.Pattern EMAIL_PATTERN =
      java.util.regex.Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
  private static final java.util.regex.Pattern PHONE_PATTERN =
      java.util.regex.Pattern.compile("^[+]?[0-9\\s()-]{6,20}$");

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "valor", columnDefinition = "VARCHAR(50)", nullable = false)
  private String valor;

  @Enumerated(EnumType.STRING)
  @Column(name = "tipo", columnDefinition = "VARCHAR(10)", nullable = false)
  private TipoMedioContacto tipo;

  @Column(name = "esPreferido", columnDefinition = "BOOLEAN")
  private boolean esPreferido = false;

  public MedioContacto(String valor, TipoMedioContacto tipo, boolean esPreferido) {
    validarSegunTipo(valor, tipo);
    this.valor = valor.trim();
    this.tipo = tipo;
    this.esPreferido = esPreferido;
  }

  public MedioContacto(String valor, TipoMedioContacto tipo) {
    this(valor, tipo, false);
  }

  public void actualizarValor(String nuevoValor) {
    validarSegunTipo(nuevoValor, this.tipo);
    this.valor = nuevoValor.trim();
  }

  private static void validarSegunTipo(String valor, TipoMedioContacto tipo) {
    if (valor == null || valor.isBlank()) {
      throw new IllegalArgumentException("El valor del medio de contacto es obligatorio.");
    }
    if (tipo == null) {
      throw new IllegalArgumentException("El tipo de medio de contacto es obligatorio.");
    }
    String valorLimpio = valor.trim();
    if (tipo == TipoMedioContacto.CORREO && !EMAIL_PATTERN.matcher(valorLimpio).matches()) {
      throw new IllegalArgumentException("El correo electrónico '" + valorLimpio + "' no tiene un formato válido (ej: contacto@comedor.org).");
    }
    if ((tipo == TipoMedioContacto.WHATSAPP || tipo == TipoMedioContacto.SMS) && !PHONE_PATTERN.matcher(valorLimpio).matches()) {
      throw new IllegalArgumentException("El teléfono o WhatsApp '" + valorLimpio + "' debe contener entre 6 y 20 dígitos válidos (ej: 011 4567-8900).");
    }
  }
}
