package ar.edu.utn.frba.ddsi.donaciones.dto.necesidad;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Periodo;


public record NecesidadCreateRequest(
    Long entidadId,
    Subcategoria subCategoria,
    Integer cantidadObjetivo,
    String descripcion,
    Periodo periodo
) {
}
