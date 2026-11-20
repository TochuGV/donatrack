package ar.edu.utn.frba.ddsi.donaciones.dto.personaHumana;

import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.DireccionDTO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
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
    @PastOrPresent(message = "La fecha de nacimiento no puede ser posterior a la fecha actual")
    LocalDate fechaNacimiento
) {
}
