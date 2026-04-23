package ar.edu.utn.frba.ddsi.donaciones.dto.necesidad;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.SubCategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.TipoDeEvento;

public record NecesidadExtraordinariaResponse(
        long necesidadId,
        long entidadId,
        SubCategoria subCategoria,
        TipoDeEvento tipoDeEvento
) {

}
