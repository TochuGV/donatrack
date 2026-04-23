package ar.edu.utn.frba.ddsi.donaciones.dto.necesidad;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.SubCategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Periodo;


public record NecesidadRecurrenteResponse(
        long necesidadId,
        long entidadId,
        SubCategoria subCategoria,
        Periodo periodo
) { }
