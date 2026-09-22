package ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria;


import jakarta.validation.constraints.*;

public record DireccionDTO (
    @NotBlank(message = "Se debe especificar la calle")
    String calle,
    @NotNull(message = "Se debe especificar una cantidad")
    @Positive(message = "La altura debe ser un numero positivo")
    Integer altura,
    @NotBlank(message = "Se debe especificar la ciudad")
    String ciudad,
    @NotBlank(message = "Se debe especificar la provincia")
    String provincia,
    @NotBlank(message = "Se debe especificar el pais")
    String pais
) {
}
