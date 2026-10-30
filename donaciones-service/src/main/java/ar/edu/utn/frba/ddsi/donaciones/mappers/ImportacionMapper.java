package ar.edu.utn.frba.ddsi.donaciones.mappers;

import ar.edu.utn.frba.ddsi.donaciones.dto.donantes.ImportacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.importador.Importacion;
import org.springframework.stereotype.Component;

@Component
public class ImportacionMapper {

  public ImportacionResponse toResponse(Importacion importacion) {
    if (importacion == null) return null;
    return new ImportacionResponse(
      importacion.getId(),
      importacion.getFecha(),
      importacion.getEstado(),
      importacion.getExitos(),
      importacion.getFallos(),
      importacion.getPorcentaje()
    );
  }
}
