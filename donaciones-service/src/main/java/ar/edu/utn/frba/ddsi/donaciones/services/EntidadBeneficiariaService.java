package ar.edu.utn.frba.ddsi.donaciones.services;


import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadExtraordinariaCreateRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadRecurrenteCreateRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadResponseDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import java.util.List;

public interface EntidadBeneficiariaService {

  List<NecesidadResponseDTO> findAllNecesidades(Long entidadiD);

  NecesidadResponseDTO findNecesidadById(Long necesidadId, Long entidadId);

  NecesidadResponseDTO createNecesidad(NecesidadExtraordinariaCreateRequest request, Long entidadiD);

  NecesidadResponseDTO createNecesidad(NecesidadRecurrenteCreateRequest request, Long entidadiD);

  NecesidadResponseDTO update(NecesidadExtraordinariaCreateRequest request);

  void deleteNecesidadById(Long necesidadId, Long entidadId);
}
