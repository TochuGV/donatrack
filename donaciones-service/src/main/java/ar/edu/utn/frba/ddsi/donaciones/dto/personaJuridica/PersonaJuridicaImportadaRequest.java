package ar.edu.utn.frba.ddsi.donaciones.dto.personaJuridica;

import ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante.DocumentoDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante.MedioContactoDTO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record PersonaJuridicaImportadaRequest(
    @NotBlank(message = "Se debe especificar la razon social")
    String razonSocial,
    @NotNull(message = "Se debe especificar el documento")
    @Valid
    DocumentoDTO documento,
    @NotNull(message = "Se debe especificar los contactos")
    @Valid
    List<MedioContactoDTO> contactos
) {}
