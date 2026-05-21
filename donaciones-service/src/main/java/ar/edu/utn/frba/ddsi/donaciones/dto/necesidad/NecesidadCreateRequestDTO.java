package ar.edu.utn.frba.ddsi.donaciones.dto.necesidad;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Periodo;


public record NecesidadCreateRequestDTO(
    Long entidadId,
    SubCategoriaDTO subCategoria,
    Integer cantidadObjetivo,
    String descripcion,
    Periodo periodo
) {
}
