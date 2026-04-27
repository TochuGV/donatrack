package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadExtraordinariaCreateRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadRecurrenteCreateRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadResponseDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.EntidadBeneficiariaRepositorio;
import ar.edu.utn.frba.ddsi.donaciones.services.EntidadBeneficiariaService;
import org.springframework.stereotype.Service;


import java.util.List;

@Service
public class EntidadBeneficiariaServiceImpl implements EntidadBeneficiariaService {
  private final EntidadBeneficiariaRepositorio entidadBeneficiariaRepositorio;
  private final NecesidadServiceImpl necesidadService;


  public EntidadBeneficiariaServiceImpl(EntidadBeneficiariaRepositorio entidadBeneficiariaRepositorio, NecesidadServiceImpl entidadService) {
    this.entidadBeneficiariaRepositorio = entidadBeneficiariaRepositorio;
    this.necesidadService = new NecesidadServiceImpl();
  }

  @Override
  public List<NecesidadResponseDTO> findAllNecesidades(Long entidadiD) {
    EntidadBeneficiaria entidad = entidadBeneficiariaRepositorio.findEntidadById(entidadiD);
    return necesidadService.findAll(entidad);
  }

  @Override
  public NecesidadResponseDTO findNecesidadById(Long necesidadId, Long entidadiD) {
    EntidadBeneficiaria entidad = entidadBeneficiariaRepositorio.findEntidadById(entidadiD);
    return necesidadService.findNecesidadById(necesidadId, entidad);
  }


  public NecesidadResponseDTO createNecesidad(NecesidadExtraordinariaCreateRequest request, Long entidadiD) {
    EntidadBeneficiaria entidad = entidadBeneficiariaRepositorio.findEntidadById(entidadiD);
    return this.necesidadService.createNecesidad(request, entidad);
  }

  public NecesidadResponseDTO createNecesidad(NecesidadRecurrenteCreateRequest request, Long entidadiD) {
    EntidadBeneficiaria entidad = entidadBeneficiariaRepositorio.findEntidadById(entidadiD);
    return this.necesidadService.createNecesidad(request, entidad);
  }

  @Override
  public NecesidadResponseDTO update(NecesidadExtraordinariaCreateRequest request) {
    return null;
  }

  @Override
  public void deleteNecesidadById(Long necesidadId, Long entidadiD) {
    EntidadBeneficiaria entidad = entidadBeneficiariaRepositorio.findEntidadById(entidadiD);
    this.necesidadService.deleteNecesidadById(necesidadId, entidad);
  }


}
