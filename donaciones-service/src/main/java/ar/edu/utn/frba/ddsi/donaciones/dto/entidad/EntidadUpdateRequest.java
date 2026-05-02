package ar.edu.utn.frba.ddsi.donaciones.dto.entidad;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.representante.Representante;

public record EntidadUpdateRequest(
    String razonSocial,
    String direccion,
    String telefono,
    Representante representante
) {
}

