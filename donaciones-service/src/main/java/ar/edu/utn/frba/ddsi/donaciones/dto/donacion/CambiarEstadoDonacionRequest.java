package ar.edu.utn.frba.ddsi.donaciones.dto.donacion;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.EstadoDonacion;

public record CambiarEstadoDonacionRequest(
    EstadoDonacion nuevoEstado,
    String motivo
) {
}
