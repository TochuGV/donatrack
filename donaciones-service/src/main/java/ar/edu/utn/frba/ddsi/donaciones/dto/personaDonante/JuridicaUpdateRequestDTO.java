package ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante;

import java.util.List;

public record JuridicaUpdateRequestDTO (
        String razonSocial,
        List<MedioContactoDTO> contactos
) {}