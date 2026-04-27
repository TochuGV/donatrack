package ar.edu.utn.frba.ddsi.donaciones.models.mapper;

import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadResponseDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;

public class NecesidadesMapper {
  public NecesidadResponseDTO toResponse(Necesidad necesidad) {
    return new NecesidadResponseDTO(
        necesidad.getNecesidadId(),
        necesidad.getBienes(),
        necesidad.getDescripcion(),
        necesidad.getTipo().getClave()
    );
  }
}
