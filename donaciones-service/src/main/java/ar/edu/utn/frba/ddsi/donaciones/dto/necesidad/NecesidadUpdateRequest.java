package ar.edu.utn.frba.ddsi.donaciones.dto.necesidad;


import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Periodo;

public record NecesidadUpdateRequest(
    String descripcion,
    Periodo periodo,
    Integer cantidadObjetivo
) {
}
