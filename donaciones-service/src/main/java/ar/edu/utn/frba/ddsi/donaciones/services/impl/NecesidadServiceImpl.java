package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadCreateRequestDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadResponseDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadUpdateRequestDTO;
import ar.edu.utn.frba.ddsi.donaciones.mappers.NecesidadesMapper;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.NecesidadRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.EntidadBeneficiariaService;
import ar.edu.utn.frba.ddsi.donaciones.services.NecesidadService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NecesidadServiceImpl implements NecesidadService {
  private final NecesidadesMapper mapper;
  //private final EntidadBeneficiariaRepository entidadBeneficiariaRepositorio;
  private final NecesidadRepository necesidadRepository;
  private final EntidadBeneficiariaService entidadBeneficiariaService;

  public NecesidadServiceImpl(NecesidadesMapper mapper, EntidadBeneficiariaRepository entidadBeneficiariaRepositorio,
                              NecesidadRepository necesidadRepository, EntidadBeneficiariaService entidadBeneficiariaService) {
    this.mapper = mapper;
    //this.entidadBeneficiariaRepositorio = entidadBeneficiariaRepositorio;
    this.necesidadRepository = necesidadRepository;
    this.entidadBeneficiariaService = entidadBeneficiariaService;
  }

  @Override
  public List<NecesidadResponseDTO> findAll() {
    return necesidadRepository.findAll().stream().map(this.mapper::toResponse).toList();
  }

  @Override
  public NecesidadResponseDTO findById(Long necesidadId) {
    return mapper.toResponse(necesidadRepository.findById(necesidadId).orElseThrow(IllegalArgumentException::new));
  }

  @Override
  public NecesidadResponseDTO create(NecesidadCreateRequestDTO request) {

   // Necesidad necesidad = necesidadRepository.findById();

    /*
    EntidadBeneficiaria entidad = entidadBeneficiariaRepositorio.findById(request.entidadId());
    Necesidad necesidad = this.mapper.toEntity(request, entidad);
    this.necesidadRepository.save(necesidad);
    return this.mapper.toResponse(necesidad);
    */
    return null;
  }

  @Override
  public NecesidadResponseDTO update(Long necesidadId, NecesidadUpdateRequestDTO request) {

    Necesidad necesidad = necesidadRepository.findById(necesidadId).orElseThrow(IllegalArgumentException::new);
    if (request.descripcion() != null) {
      necesidad.cambiarDescripcion(request.descripcion());
    }

    if (request.periodo() != null) {
      necesidad.cambiarPeriodo(request.periodo());
    }

    if (request.cantidadObjetivo() != null) {
      necesidad.cambiarCantidadObjetivo(request.cantidadObjetivo());
    }

    necesidadRepository.save(necesidad);
    return this.mapper.toResponse(necesidad);

  }

  @Override
  public void delete(Long id) {
    Necesidad necesidad = necesidadRepository.findById(id).orElseThrow(IllegalArgumentException::new);
    this.necesidadRepository.delete(necesidad);
  }

}
