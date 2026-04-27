package ar.edu.utn.frba.ddsi.donaciones.dto.entidad;

import java.util.List;

public record EntidadResponseDTO(
    Long entidadId,
    String razonSocial,
    String direccion,
    String telefono,
    List<String> representantes
) {
}
