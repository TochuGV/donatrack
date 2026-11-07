package ar.edu.utn.frba.ddsi.donaciones.dto.personaHumana;

import ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante.DocumentoDTO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record PersonaHumanaImportadaRequest(
    @NotBlank(message = "Se debe especificar el nombre de la persona")
    String nombre,
    @NotBlank(message = "Se debe especificar el apellido de la persona")
    String apellido,
    @NotNull(message = "Se debe especificar el documento de la persona")
    @Valid
    DocumentoDTO documento,
    @NotNull(message = "Se debe especificar los contactos de la persona")
    @Valid
    List<MedioContactoHumanoDTO> contactos
) {}
