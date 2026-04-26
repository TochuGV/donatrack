package ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante;

import java.util.List;

public record HumanaUpdateRequestDTO (
        String nombre,
        String apellido,
        List<MedioContactoDTO> contactos
) {}