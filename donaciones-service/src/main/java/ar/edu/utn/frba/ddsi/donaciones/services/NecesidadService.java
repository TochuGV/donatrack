package ar.edu.utn.frba.ddsi.donaciones.services;


import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadCreateRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadResponseDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadUpdateRequest;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import java.util.List;

public interface NecesidadService {
  public List<Necesidad> findAllNecesidades();

  public NecesidadResponseDTO createNecesidad(NecesidadCreateRequest request);

  public NecesidadResponseDTO findNecesidadById(Long necesidadId);

  public NecesidadResponseDTO updateNecesidad(Long necesidadId, NecesidadUpdateRequest request);

  public void deleteNecesidadById(Long necesidadId, Long entidadId);

}
