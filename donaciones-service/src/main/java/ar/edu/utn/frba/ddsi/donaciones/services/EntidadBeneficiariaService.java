package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.EntidadBeneficiariaCreateRequestDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.EntidadBeneficiariaResponseDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.EntidadBeneficiariaUpdateRequestDTO;

import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.NecesidadEntidadResponseDTO;
import java.util.List;

public interface EntidadBeneficiariaService {
  List<EntidadBeneficiariaResponseDTO> findAll();

  EntidadBeneficiariaResponseDTO findById(Long id);

  EntidadBeneficiariaResponseDTO create(EntidadBeneficiariaCreateRequestDTO request);

  EntidadBeneficiariaResponseDTO update(Long id, EntidadBeneficiariaUpdateRequestDTO request);

  void delete(Long id);

  List<NecesidadEntidadResponseDTO> findNecesidadesByEntidadId(Long id);
}
