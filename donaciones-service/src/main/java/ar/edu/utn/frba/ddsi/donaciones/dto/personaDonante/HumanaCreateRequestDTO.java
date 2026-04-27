package ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante;

import java.util.List;

public record HumanaCreateRequestDTO(
        String nombre,
        String apellido,
        DocumentoDTO documento,
        List<MedioContactoDTO> contactos
) {}