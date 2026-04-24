package ar.edu.utn.frba.ddsi.donaciones.dto.necesidad;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.ItemBien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.SubCategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.TipoDeEvento;
import java.util.List;


public record NecesidadExtraordinariaCreateRequest(
    SubCategoria subCategoria,
    List<ItemBien> bienes,
    long entidadId,
    String descripcion,
    TipoDeEvento tipoDeEvento
) {
}
