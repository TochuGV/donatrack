package ar.edu.utn.frba.ddsi.donaciones.dto.necesidad;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Periodo;

public record NecesidadResponseDTO(
    Long necesidadId,
    Integer cantidadObjetivo,
    Subcategoria subcategoria,
    String descripcion,
    Periodo periodo
) {
}
