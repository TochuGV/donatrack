package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadCreateRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadResponseDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadUpdateRequest;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.mappers.NecesidadesMapper;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.NecesidadRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.EntidadBeneficiariaService;
import ar.edu.utn.frba.ddsi.donaciones.services.NecesidadService;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class NecesidadServiceImpl implements NecesidadService {
  private final NecesidadesMapper mapper;
  private final EntidadBeneficiariaRepository entidadBeneficiariaRepositorio;
  private final NecesidadRepository necesidadRepository;

  public NecesidadServiceImpl(NecesidadesMapper mapper, EntidadBeneficiariaService entidadBeneficiariaService, EntidadBeneficiariaRepository entidadBeneficiariaRepositorio, NecesidadRepository necesidadRepository) {
    this.mapper = mapper;
    this.entidadBeneficiariaRepositorio = entidadBeneficiariaRepositorio;
    this.necesidadRepository = necesidadRepository;
  }

  @Override
  public List<Necesidad> findAllNecesidades() {
    return necesidadRepository.findAll();
  }

  @Override
  public NecesidadResponseDTO findNecesidadById(Long necesidadId) {
    return this.mapper.toResponse(necesidadRepository.findById(necesidadId));
  }

  // Como no puedo guardar la necesidad en una variable local hago un array tipo necesidad guardo la necesidad y la devuelvo
  @Override
  public NecesidadResponseDTO updateNecesidad(Long necesidadId, NecesidadUpdateRequest request) {
    Necesidad necesidad = necesidadRepository.findById(necesidadId);
    if (request.descripcion() != null) {
      necesidad.cambiarDescripcion(request.descripcion());
    }
    if (request.periodo() != null) {
      necesidad.cambiarPeriodo(request.periodo());
    }
    necesidadRepository.update(necesidad);
    return this.mapper.toResponse(necesidad);
  }

  @Override
  public NecesidadResponseDTO createNecesidad(NecesidadCreateRequest request) {
    EntidadBeneficiaria entidad = entidadBeneficiariaRepositorio.findEntidadById(request.entidadId());
    Necesidad necesidad = this.mapper.toEntity(request, entidad);
    this.necesidadRepository.save(necesidad);
    return this.mapper.toResponse(necesidad);
  }

  @Override
  public void deleteNecesidadById(Long necesidadId, Long entidadId) {
    necesidadRepository.delete(necesidadId, entidadId);
  }

}
