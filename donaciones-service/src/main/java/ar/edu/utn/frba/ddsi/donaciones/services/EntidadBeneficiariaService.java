package ar.edu.utn.frba.ddsi.donaciones.services;


import ar.edu.utn.frba.ddsi.donaciones.dto.entidad.EntidadCreateRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidad.EntidadResponseDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidad.EntidadUpdateRequest;
import java.util.List;

public interface EntidadBeneficiariaService {

  List<EntidadResponseDTO> findAll();

  EntidadResponseDTO findEntidadById(Long entidadId);

  EntidadResponseDTO createEntidad(EntidadCreateRequest request);

  EntidadResponseDTO updateEntidad(Long entidadId, EntidadUpdateRequest request);

  void deleteById(Long iD);

  /*
  List<NecesidadResponseDTO> findAllNecesidades(Long entidadId);

  NecesidadResponseDTO findNecesidadById(Long necesidadId, Long entidadId);

  NecesidadResponseDTO createNecesidad(NecesidadExtraordinariaCreateRequest request, Long entidadiD);

  NecesidadResponseDTO createNecesidad(NecesidadRecurrenteCreateRequest request, Long entidadiD);

  NecesidadResponseDTO updateNecesidad(Long necesidadId, Long entidadId, NecesidadUpdateRequest request);

  void deleteNecesidadById(Long necesidadId, Long entidadId);
 */

}
