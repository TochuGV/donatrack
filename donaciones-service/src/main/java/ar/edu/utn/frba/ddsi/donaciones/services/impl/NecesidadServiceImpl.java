package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadCreateRequestDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadResponseDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadUpdateRequestDTO;
import ar.edu.utn.frba.ddsi.donaciones.mappers.NecesidadesMapper;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.NecesidadRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.NecesidadService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NecesidadServiceImpl implements NecesidadService {
  private final NecesidadesMapper mapper;
  private final EntidadBeneficiariaRepository entidadBeneficiariaRepositorio;
  private final NecesidadRepository necesidadRepository;

  public NecesidadServiceImpl(NecesidadesMapper mapper, EntidadBeneficiariaRepository entidadBeneficiariaRepositorio,
                              NecesidadRepository necesidadRepository) {
    this.mapper = mapper;
    this.entidadBeneficiariaRepositorio = entidadBeneficiariaRepositorio;
    this.necesidadRepository = necesidadRepository;
  }

  @Override
  public List<NecesidadResponseDTO> findAll() {
    return null;
    //return necesidadRepository.findAll();
  }

  @Override
  public NecesidadResponseDTO findById(Long id) {
    return null;
    //return this.mapper.toResponse(necesidadRepository.findById(necesidadId));
  }

  @Override
  public NecesidadResponseDTO create(NecesidadCreateRequestDTO request) {
    return null;
    /*
    EntidadBeneficiaria entidad = entidadBeneficiariaRepositorio.findById(request.entidadId());
    Necesidad necesidad = this.mapper.toEntity(request, entidad);
    this.necesidadRepository.save(necesidad);
    return this.mapper.toResponse(necesidad);
    */
  }

  @Override
  public NecesidadResponseDTO update(Long id, NecesidadUpdateRequestDTO request) {
    return null;
    /*
    Necesidad necesidad = necesidadRepository.findById(necesidadId);
    if (request.descripcion() != null) {
      necesidad.cambiarDescripcion(request.descripcion());
    }

    if (request.periodo() != null) {
      necesidad.cambiarPeriodo(request.periodo());
    }

    if (request.cantidadObjetivo() != null) {
      necesidad.cambiarCantidadObjetivo(request.cantidadObjetivo());
    }

    necesidadRepository.update(necesidad);
    return this.mapper.toResponse(necesidad);
    */
  }

  @Override
  public void delete(Long id) {
    //necesidadRepository.delete(necesidadId, entidadId);
  }

}
