package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadExtraordinariaCreateRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadUpdateEventoRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadRecurrenteCreateRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadUpdatePeriodoRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadResponseDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import java.util.List;

public interface NecesidadService {
  public List<NecesidadResponseDTO> findAll(EntidadBeneficiaria entidadBeneficiaria);

  public NecesidadResponseDTO createNecesidad(NecesidadExtraordinariaCreateRequest request, EntidadBeneficiaria entidadBeneficiaria);

  public NecesidadResponseDTO createNecesidad(NecesidadRecurrenteCreateRequest request, EntidadBeneficiaria entidadBeneficiaria);

  public NecesidadResponseDTO findNecesidadById(long necesidadId, EntidadBeneficiaria entidadBeneficiaria);

  public NecesidadResponseDTO updateNecesidad(long necesidadId, EntidadBeneficiaria entidadBeneficiaria, NecesidadUpdateEventoRequest request);

  public NecesidadResponseDTO updateNecesidad(long necesidadId, EntidadBeneficiaria entidadBeneficiaria, NecesidadUpdatePeriodoRequest request);

  void deleteNecesidadById(long necesidadId, EntidadBeneficiaria entidadBeneficiaria);

}
