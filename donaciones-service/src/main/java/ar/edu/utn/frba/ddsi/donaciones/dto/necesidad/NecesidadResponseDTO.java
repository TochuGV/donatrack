package ar.edu.utn.frba.ddsi.donaciones.dto.necesidad;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.ItemBien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.SubCategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Periodo;
import java.util.List;

public record NecesidadResponseDTO(
    Long necesidadId,
    Integer cantidadObjetivo,
    SubCategoria subCategoria,
    String descripcion,
    Periodo periodo
) {
}
