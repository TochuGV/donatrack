package ar.edu.utn.frba.ddsi.donaciones.dto.necesidad;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.SubCategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.TipoDeEvento;


public record NecesidadExtraordinariaCreateRequest(
        SubCategoria subCategoria,
        long cantidad,
        long entidadId,
        String descripcion,
        TipoDeEvento tipoDeEvento
    ) { }
