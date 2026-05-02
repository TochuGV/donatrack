package ar.edu.utn.frba.ddsi.donaciones.dto.necesidad;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.SubCategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Periodo;


public record NecesidadCreateRequest(
    Long entidadId,
    SubCategoria subCategoria,
    Integer cantidadObjetivo,
    String descripcion,
    Periodo periodo
) {
}
