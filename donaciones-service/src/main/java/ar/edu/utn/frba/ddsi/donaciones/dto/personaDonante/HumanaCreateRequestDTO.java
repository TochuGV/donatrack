package ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante;

import java.util.List;

public record HumanaCreateRequestDTO(
        String nombre,
        String apellido,
        String tipoDocumento,
        String numeroDocumento,
        List<MedioContactoDTO> contactos
) {}