package ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante;

import java.util.List;

public record DonanteUpdateRequestDTO(
        String nombre,
        String apellido,
        String razonSocial,
        List<MedioContactoDTO> contactos
) {}