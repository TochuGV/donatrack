package ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.entidadBeneficiaria;

import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.personaDonante.MedioContactoDTO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record RepresentanteDTO(
    @NotBlank(message = "Se debe especificar el nombre del representante")
    String nombre,
    @NotBlank(message = "Se debe especificar el apellido del representante")
    String apellido,
    @NotNull(message = "Se debe indicar el medio de contacto del representante")
    @Valid
    MedioContactoDTO medioDeContacto,
    Long id
) {
}