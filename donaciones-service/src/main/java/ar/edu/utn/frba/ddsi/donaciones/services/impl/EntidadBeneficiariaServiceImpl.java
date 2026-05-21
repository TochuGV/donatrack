package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.EntidadBeneficiariaCreateRequestDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.EntidadBeneficiariaResponseDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.EntidadBeneficiariaUpdateRequestDTO;
import ar.edu.utn.frba.ddsi.donaciones.mappers.EntidadBeneficiriaMapper;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.EntidadBeneficiariaService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EntidadBeneficiariaServiceImpl implements EntidadBeneficiariaService {
  private final EntidadBeneficiariaRepository entidadBeneficiariaRepositorio;
  private final EntidadBeneficiriaMapper entidadMapper;

  public EntidadBeneficiariaServiceImpl(EntidadBeneficiariaRepository entidadBeneficiariaRepositorio,
                                        EntidadBeneficiriaMapper entidadMapper) {
    this.entidadBeneficiariaRepositorio = entidadBeneficiariaRepositorio;

    this.entidadMapper = entidadMapper;
  }

  @Override
  public List<EntidadBeneficiariaResponseDTO> findAll() {
    return null;
    //return entidadBeneficiariaRepositorio.findAll().stream().map(this.entidadMapper::toResponse).toList();
  }

  @Override
  public EntidadBeneficiariaResponseDTO findById(Long id) {
    return null;
    //return this.entidadMapper.toResponse(entidadBeneficiariaRepositorio.findById(id));
  }

  @Override
  public EntidadBeneficiariaResponseDTO create(EntidadBeneficiariaCreateRequestDTO request) {
    return null;
    /*
    EntidadBeneficiaria entidad = this.entidadMapper.toEntity(request);
    entidadBeneficiariaRepositorio.save(entidad);
    return this.entidadMapper.toResponse(entidad);
    */
  }

  // Para evitar hacer dos metodos parecidos, tanto para borrar representantes o para agregarlos
  // decidimos que la lista de representantes de la entidad sea pisada por la nueva.
  @Override
  public EntidadBeneficiariaResponseDTO update(Long entidadId, EntidadBeneficiariaUpdateRequestDTO request) {
    return null;
    /*
    EntidadBeneficiaria entidad = entidadBeneficiariaRepositorio.findById(entidadId);

    if (request.representantes() != null) {
      List<Representante> representantes = request.representantes().stream().map(this.entidadMapper::toEntity).toList();
      entidad.reemplazarRepresentantes(representantes);
    }

    if (request.telefono() != null) {
      entidad.cambiarTelefono(request.telefono());
    }

    entidadBeneficiariaRepositorio.update(entidad);
    return this.entidadMapper.toResponse(entidad);
    */
  }

  @Override
  public void delete(Long id) {
    /*
    EntidadBeneficiaria entidad = entidadBeneficiariaRepositorio.findById(entidadId);
    this.entidadBeneficiariaRepositorio.delete(entidad);
    */
  }
}
