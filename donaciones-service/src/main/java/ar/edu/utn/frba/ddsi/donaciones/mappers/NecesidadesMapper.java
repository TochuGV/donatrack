package ar.edu.utn.frba.ddsi.donaciones.mappers;

import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadExtraordinariaCreateRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadRecurrenteCreateRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadResponseDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.NecesidadExtraordinariaEstrategia;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.NecesidadRecurrenteEstrategia;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.TipoNecesidadEstrategia;
import org.springframework.stereotype.Component;

@Component
public class NecesidadesMapper {
  public NecesidadResponseDTO toResponse(Necesidad necesidad) {
    return new NecesidadResponseDTO(
        necesidad.getNecesidadId(),
        necesidad.getBienes(),
        necesidad.getDescripcion(),
        necesidad.getTipo().getClave()
    );
  }

  public Necesidad toEntityExtraordinaria(NecesidadExtraordinariaCreateRequest request) {
    TipoNecesidadEstrategia necesidadExtraordinaria = new NecesidadExtraordinariaEstrategia(request.evento());
    return new Necesidad(
        0L,
        request.bienes().getFirst().conseguirSubcategoria(),
        request.descripcion(),
        necesidadExtraordinaria, request.bienes()
    );
  }

  public Necesidad toEntityRecurrente(NecesidadRecurrenteCreateRequest request) {
    TipoNecesidadEstrategia necesidadRecurrente = new NecesidadRecurrenteEstrategia(request.periodo());
    return new Necesidad(
        0L,
            request.bienes().getFirst().conseguirSubcategoria(),
            request.descripcion(),
            necesidadRecurrente,
            request.bienes()
    );
  }

}
