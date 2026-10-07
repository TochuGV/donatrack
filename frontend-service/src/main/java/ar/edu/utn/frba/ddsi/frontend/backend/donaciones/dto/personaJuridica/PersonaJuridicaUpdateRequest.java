package ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.personaJuridica;

import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.personaDonante.MedioContactoDTO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record PersonaJuridicaUpdateRequest(
    @NotBlank(message = "Se debe especificar la razon social")
    String razonSocial,
    @NotNull(message = "Se debe especificar los contactos")
    @Valid
    List<MedioContactoDTO> contactos
) {}