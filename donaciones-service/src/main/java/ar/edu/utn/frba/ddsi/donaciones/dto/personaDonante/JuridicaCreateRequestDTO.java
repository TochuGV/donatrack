package ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante;

import java.util.List;

public record JuridicaCreateRequestDTO(
        String razonSocial,
        DocumentoDTO documento,
        List<MedioContactoDTO> contactos
) {}