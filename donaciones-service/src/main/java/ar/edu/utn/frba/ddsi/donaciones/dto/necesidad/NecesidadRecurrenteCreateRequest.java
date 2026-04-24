package ar.edu.utn.frba.ddsi.donaciones.dto.necesidad;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.ItemBien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.SubCategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Periodo;

import java.util.List;


public record NecesidadRecurrenteCreateRequest(
    long entidadId,
    List<ItemBien> bienes,
    SubCategoria subCategoria,
    String descripcion,
    Periodo periodo
) {
}
