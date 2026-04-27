package ar.edu.utn.frba.ddsi.donaciones.dto.entidad;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.representante.Representante;

import java.util.ArrayList;
import java.util.List;

public record EntidadCreateRequest(
    String razonSocial,
    String direccion,
    String telefono,
    List<Representante> representantes
) {
}
