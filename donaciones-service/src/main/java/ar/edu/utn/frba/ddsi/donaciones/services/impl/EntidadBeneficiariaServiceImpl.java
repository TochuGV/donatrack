package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.entidad.EntidadCreateRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidad.EntidadResponseDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidad.EntidadUpdateRequest;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.mappers.EntidadBeneficiriaMapper;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.EntidadBeneficiariaService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EntidadBeneficiariaServiceImpl implements EntidadBeneficiariaService {
  private final EntidadBeneficiariaRepository entidadBeneficiariaRepositorio;
  // private final NecesidadServiceImpl necesidadService;
  private final EntidadBeneficiriaMapper entidadMapper;

  public EntidadBeneficiariaServiceImpl(EntidadBeneficiariaRepository entidadBeneficiariaRepositorio,
                                        NecesidadServiceImpl necesidadService, EntidadBeneficiriaMapper entidadMapper) {
    this.entidadBeneficiariaRepositorio = entidadBeneficiariaRepositorio;
    // this.necesidadService = necesidadService;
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
    if (request.representante() != null) {
      entidad.agregarRepresentante(request.representante());
      //TODO: crear request para eliminar representante
    }
    if (request.telefono() != null) {
      entidad.cambiarTelefono(request.telefono());
    }
    entidadBeneficiariaRepositorio.update(entidad);
    return this.entidadMapper.toResponse(entidad);
  }

  @Override
  public void deleteById(Long entidadId) {
    EntidadBeneficiaria entidad = entidadBeneficiariaRepositorio.findEntidadById(entidadId);
    this.entidadBeneficiariaRepositorio.delete(entidad);
  }

  //NECESIDADES

  /*
  @Override
  public List<NecesidadResponseDTO> findAllNecesidades(Long entidadiD) {
    EntidadBeneficiaria entidad = entidadBeneficiariaRepositorio.findEntidadById(entidadiD);
    return necesidadService.findAllNecesidades(entidad);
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
*/

}
