package ar.edu.utn.frba.ddsi.donaciones.dto.necesidad;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.ItemBien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.TipoDeEvento;
import java.util.List;

public record NecesidadExtraordinariaCreateRequest(
    List<ItemBien> bienes,
    String descripcion,
    TipoDeEvento evento
) {
}
