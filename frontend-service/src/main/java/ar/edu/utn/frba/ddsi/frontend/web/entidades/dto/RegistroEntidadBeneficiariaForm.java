package ar.edu.utn.frba.ddsi.frontend.web.entidades.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegistroEntidadBeneficiariaForm {

  @NotBlank(message = "La razón social es obligatoria (ej: Comedor Los Bajitos)")
  @Size(max = 50, message = "La razón social no puede superar los 50 caracteres")
  private String razonSocial;

  @NotBlank(message = "El teléfono institucional es obligatorio (ej: 011 4567-8900)")
  @Size(max = 20, message = "El teléfono no puede superar los 20 caracteres")
  @Pattern(regexp = "^[+]?[0-9\\s()-]{6,20}$", message = "El teléfono institucional debe contener entre 6 y 20 dígitos válidos (ej: 011 4567-8900)")
  private String telefono;

  @NotBlank(message = "La calle es obligatoria (ej: Av. Medrano)")
  private String calle;

  @NotNull(message = "La altura es obligatoria (ej: 951)")
  @Positive(message = "La altura debe ser un número positivo mayor a 0")
  private Integer altura;

  @NotBlank(message = "La localidad o ciudad es obligatoria (ej: Almagro / CABA)")
  private String ciudad;

  @NotBlank(message = "La provincia es obligatoria (ej: Buenos Aires)")
  private String provincia;

  @NotBlank(message = "El país es obligatorio (ej: Argentina)")
  private String pais = "Argentina";

  @NotBlank(message = "El nombre del referente es obligatorio (ej: Juan)")
  private String representanteNombre;

  @NotBlank(message = "El apellido del referente es obligatorio (ej: Pérez)")
  private String representanteApellido;

  @NotBlank(message = "Seleccioná el tipo de medio de contacto")
  @Pattern(regexp = "^(CORREO|WHATSAPP|SMS)$", message = "El tipo de medio de contacto debe ser Correo, WhatsApp o Teléfono/SMS")
  private String medioContactoTipo = "CORREO";

  @NotBlank(message = "El medio de contacto del referente es obligatorio (ej: contacto@comedor.org)")
  @Size(max = 50, message = "El medio de contacto no puede superar los 50 caracteres")
  private String medioContactoValor;

  @NotBlank(message = "El nombre de usuario institucional es obligatorio (ej: comedor_sol)")
  @Size(min = 3, max = 50, message = "El nombre de usuario debe tener entre 3 y 50 caracteres")
  private String nombreUsuario;

  @AssertTrue(message = "Debés aceptar los términos y condiciones de participación para continuar")
  private boolean aceptoTerminos;
}
