package ar.edu.utn.frba.ddsi.donaciones.dto.entidad;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.direccion.Direccion;
import java.util.List;

public record EntidadUpdateRequest(
    String razonSocial,
    Direccion direccion,
    String telefono,
    List<RepresentanteDTO> representantes
) {
}

