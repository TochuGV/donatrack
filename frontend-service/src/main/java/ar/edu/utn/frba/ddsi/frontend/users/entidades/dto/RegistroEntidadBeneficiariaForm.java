package ar.edu.utn.frba.ddsi.frontend.users.entidades.dto;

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

  @NotBlank(message = "La razón social es obligatoria")
  @Size(max = 50, message = "La razón social no puede superar los 50 caracteres")
  private String razonSocial;

  @NotBlank(message = "El teléfono institucional es obligatorio")
  @Size(max = 20, message = "El teléfono no puede superar los 20 caracteres")
  private String telefono;

  @NotBlank(message = "La calle es obligatoria")
  private String calle;

  @NotNull(message = "La altura es obligatoria")
  @Positive(message = "La altura debe ser un número positivo")
  private Integer altura;

  @NotBlank(message = "La localidad o ciudad es obligatoria")
  private String ciudad;

  @NotBlank(message = "La provincia es obligatoria")
  private String provincia;

  @NotBlank(message = "El país es obligatorio")
  private String pais = "Argentina";

  @NotBlank(message = "El nombre del representante es obligatorio")
  private String representanteNombre;

  @NotBlank(message = "El apellido del representante es obligatorio")
  private String representanteApellido;

  @NotBlank(message = "Debe seleccionar el tipo de medio de contacto")
  @Pattern(regexp = "^(CORREO|WHATSAPP|SMS)$", message = "El tipo de medio de contacto debe ser CORREO, WHATSAPP o SMS")
  private String medioContactoTipo = "CORREO";

  @NotBlank(message = "El valor del medio de contacto es obligatorio")
  private String medioContactoValor;

  @NotBlank(message = "El nombre de usuario es obligatorio")
  @Size(min = 3, max = 50, message = "El nombre de usuario debe tener entre 3 y 50 caracteres")
  private String nombreUsuario;

  @AssertTrue(message = "Debe aceptar los términos y condiciones de la plataforma")
  private boolean aceptoTerminos;
}
