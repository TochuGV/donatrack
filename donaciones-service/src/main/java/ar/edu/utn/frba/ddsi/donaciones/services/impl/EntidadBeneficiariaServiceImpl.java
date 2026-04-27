package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.entidad.EntidadCreateRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidad.EntidadResponseDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidad.EntidadUpdateRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadExtraordinariaCreateRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadRecurrenteCreateRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadResponseDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadUpdateRequest;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.mapper.EntidadBeneficiriaMapper;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.EntidadBeneficiariaRepositorio;
import ar.edu.utn.frba.ddsi.donaciones.services.EntidadBeneficiariaService;
import org.springframework.stereotype.Service;


import java.util.List;

@Service
public class EntidadBeneficiariaServiceImpl implements EntidadBeneficiariaService {
  private final EntidadBeneficiariaRepositorio entidadBeneficiariaRepositorio;
  private final NecesidadServiceImpl necesidadService;
  private final EntidadBeneficiriaMapper entidadMapper;

  public EntidadBeneficiariaServiceImpl(EntidadBeneficiariaRepositorio entidadBeneficiariaRepositorio, 
                                        NecesidadServiceImpl necesidadService, EntidadBeneficiriaMapper entidadMapper) {
    this.entidadBeneficiariaRepositorio = entidadBeneficiariaRepositorio;
    this.necesidadService = necesidadService;
    this.entidadMapper = entidadMapper;
  }

  @Override
  public List<EntidadResponseDTO> findAll() {
    return entidadBeneficiariaRepositorio.findAll().stream().map(this.entidadMapper::toResponse).toList();
  }

  @Override
  public EntidadResponseDTO findEntidadById(Long entidadId) {
    return this.entidadMapper.toResponse(entidadBeneficiariaRepositorio.findEntidadById(entidadId));
  }

  @Override
  public EntidadResponseDTO createEntidad(EntidadCreateRequest request) {
    EntidadBeneficiaria entidad = this.entidadMapper.toEntity(request);
    entidadBeneficiariaRepositorio.save(entidad);
    return this.entidadMapper.toResponse(entidad);
  }

  @Override
  public EntidadResponseDTO updateEntidad(Long entidadId, EntidadUpdateRequest request) {
    EntidadBeneficiaria entidad = entidadBeneficiariaRepositorio.findEntidadById(entidadId);
    entidad.actualizarDatos(request);
    entidadBeneficiariaRepositorio.update(entidad);
    return this.entidadMapper.toResponse(entidad);
  }

  @Override
  public void deleteById(Long entidadId) {
    EntidadBeneficiaria entidad = entidadBeneficiariaRepositorio.findEntidadById(entidadId);
    this.entidadBeneficiariaRepositorio.delete(entidad);
  }

  //NECESIDADES
  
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

  @Override
  public NecesidadResponseDTO createNecesidad(NecesidadExtraordinariaCreateRequest request, Long entidadiD) {
    EntidadBeneficiaria entidad = entidadBeneficiariaRepositorio.findEntidadById(entidadiD);
    return this.necesidadService.createNecesidad(request, entidad);
  }

  @Override
  public NecesidadResponseDTO createNecesidad(NecesidadRecurrenteCreateRequest request, Long entidadiD) {
    EntidadBeneficiaria entidad = entidadBeneficiariaRepositorio.findEntidadById(entidadiD);
    return this.necesidadService.createNecesidad(request, entidad);
  }

  @Override
  public NecesidadResponseDTO updateNecesidad(Long necesidadId, Long entidadId, NecesidadUpdateRequest request) {
    EntidadBeneficiaria entidad = entidadBeneficiariaRepositorio.findEntidadById(entidadId);
    return this.necesidadService.updateNecesidad(necesidadId, entidad, request);
  }

  @Override
  public void deleteNecesidadById(Long necesidadId, Long entidadiD) {
    EntidadBeneficiaria entidad = entidadBeneficiariaRepositorio.findEntidadById(entidadiD);
    this.necesidadService.deleteNecesidadById(necesidadId, entidad);
  }


}
