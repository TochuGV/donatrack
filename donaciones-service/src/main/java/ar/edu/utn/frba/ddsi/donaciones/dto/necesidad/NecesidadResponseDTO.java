package ar.edu.utn.frba.ddsi.donaciones.dto.necesidad;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.ItemBien;
import java.util.List;

public record NecesidadResponseDTO(
    Long necesidadId,
    List<ItemBien> bienes,
    String descripcion,
    String tipoNecesidad // Extraordinaria o Recurrente
) {

}
