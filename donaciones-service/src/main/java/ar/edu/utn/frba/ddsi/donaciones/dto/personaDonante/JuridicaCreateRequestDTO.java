package ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante;

import java.util.List;

public record JuridicaCreateRequestDTO(
        String razonSocial,
        String tipoDocumento,
        String numeroDocumento,
        List<MedioContactoDTO> contactos
) {}