package ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.personaHumana;

import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.entidadBeneficiaria.DireccionDTO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;

public record PersonaHumanaUpdateRequest(
    @NotNull(message = "Se debe especificar la dirección")
    @Valid
    DireccionDTO direccion,
    @NotEmpty(message = "Se debe especificar al menos un medio de contacto")
    @Valid
    List<MedioContactoHumanoDTO> contactos,
    String genero,
    LocalDate fechaNacimiento
) {
}
