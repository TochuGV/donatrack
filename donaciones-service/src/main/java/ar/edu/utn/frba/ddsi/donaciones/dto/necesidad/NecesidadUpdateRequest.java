package ar.edu.utn.frba.ddsi.donaciones.dto.necesidad;


import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Periodo;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.TipoDeEvento;

public record NecesidadUpdateRequest(
    String descripcion,
    Periodo periodo,
    TipoDeEvento evento
) {
}
