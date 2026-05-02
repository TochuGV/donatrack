package ar.edu.utn.frba.ddsi.donaciones.mappers;

import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadCreateRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadResponseDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import org.springframework.stereotype.Component;

@Component
public class NecesidadesMapper {
  public NecesidadResponseDTO toResponse(Necesidad necesidad) {
    return new NecesidadResponseDTO(
        necesidad.getNecesidadId(),
        necesidad.getCantidadObjetivo(),
        necesidad.getSubCategoria(),
        necesidad.getDescripcion(),
        necesidad.getPeriodo()
    );
  }

  public Necesidad toEntity(NecesidadCreateRequest request, EntidadBeneficiaria entidad) {
    return new Necesidad(
        0L,
        request.subCategoria(),
        request.descripcion(),
        request.periodo(),
        0,
        request.cantidadObjetivo(),
        entidad

    );
  }

}
