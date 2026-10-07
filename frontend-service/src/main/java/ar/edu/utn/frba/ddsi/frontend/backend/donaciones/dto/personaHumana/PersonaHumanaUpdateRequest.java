package ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.personaHumana;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record PersonaHumanaUpdateRequest(
    @NotBlank(message = "Se debe especificar el nombre de la persona")
    String nombre,
    @NotBlank(message = "Se debe especificar el apellido de la persona")
    String apellido,
    @NotNull(message = "Se debe especificar los contactos de la persona")
    @Valid
    List<MedioContactoHumanoDTO> contactos
) {}