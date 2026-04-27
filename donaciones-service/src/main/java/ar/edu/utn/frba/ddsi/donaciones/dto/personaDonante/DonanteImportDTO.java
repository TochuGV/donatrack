package ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante;

import java.util.List;

public record DonanteImportDTO(
        String tipoPersona,
        String nombre,
        DocumentoDTO documento,
        List<MedioContactoDTO> contactos
) {
}
