package ar.edu.utn.frba.ddsi.donaciones.dto.necesidad;


import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.TipoDeEvento;


public record NecesidadUpdateEventoRequest(
    TipoDeEvento evento
) {
}
