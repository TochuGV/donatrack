package ar.edu.utn.frba.ddsi.donaciones.dto.entidad;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.representante.Representante;

import java.util.List;

public record EntidadResponseDTO(
    Long entidadId,
    String razonSocial,
    String direccion,
    String telefono,
    List<Representante> representantes
) {
}
