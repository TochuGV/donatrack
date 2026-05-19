package ar.edu.utn.frba.ddsi.donaciones.dto.personaJuridica;

import ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante.MedioContactoDTO;

import java.util.List;

public record PersonaJuridicaUpdateRequestDTO(
        String razonSocial,
        List<MedioContactoDTO> contactos
) {}