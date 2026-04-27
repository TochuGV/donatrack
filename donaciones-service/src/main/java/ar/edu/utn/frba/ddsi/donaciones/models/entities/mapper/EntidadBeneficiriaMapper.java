package ar.edu.utn.frba.ddsi.donaciones.models.entities.mapper;

import ar.edu.utn.frba.ddsi.donaciones.dto.entidad.EntidadCreateRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidad.EntidadResponseDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import java.util.ArrayList;
import org.springframework.stereotype.Component;

@Component
public class EntidadBeneficiriaMapper {
  public EntidadResponseDTO toResponse(EntidadBeneficiaria entidad) {
    return new EntidadResponseDTO(
        entidad.getEntidadId(),
        entidad.getRazonSocial(),
        entidad.getDireccion(),
        entidad.getTelefono(),
        entidad.obtenerRepresentantes()
    );
  }

  public EntidadBeneficiaria toEntity(EntidadCreateRequest request) {
    return new EntidadBeneficiaria(
        0L,
        request.razonSocial(),
        request.direccion(),
        request.telefono(),
        request.representantes(),
        new ArrayList<>()
    );
  }
}
