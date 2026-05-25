package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.entidad.EntidadCreateRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidad.EntidadResponseDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidad.EntidadUpdateRequest;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.mappers.EntidadBeneficiariaMapper;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.representante.Representante;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.EntidadBeneficiariaService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EntidadBeneficiariaServiceImpl implements EntidadBeneficiariaService {
  private final EntidadBeneficiariaRepository entidadBeneficiariaRepositorio;
  private final EntidadBeneficiariaMapper entidadMapper;

  public EntidadBeneficiariaServiceImpl(EntidadBeneficiariaRepository entidadBeneficiariaRepositorio,
                                        EntidadBeneficiariaMapper entidadMapper) {
    this.entidadBeneficiariaRepositorio = entidadBeneficiariaRepositorio;

    this.entidadMapper = entidadMapper;
  }

  @Override
  public List<EntidadResponseDTO> findAll() {
    return entidadBeneficiariaRepositorio.findAll().stream().map(this.entidadMapper::toResponse).toList();
  }

  @Override
  public EntidadResponseDTO findEntidadById(Long entidadId) {
    return this.entidadMapper.toResponse(entidadBeneficiariaRepositorio.findById(entidadId));
  }

  @Override
  public EntidadResponseDTO createEntidad(EntidadCreateRequest request) {
    EntidadBeneficiaria entidad = this.entidadMapper.toEntity(request);
    entidadBeneficiariaRepositorio.save(entidad);
    return this.entidadMapper.toResponse(entidad);
  }

  // Para evitar hacer dos metodos parecidos, tanto para borrar representantes o para agregarlos
  // decidimos que la lista de representantes de la entidad sea pisada por la nueva.
  @Override
  public EntidadResponseDTO updateEntidad(Long entidadId, EntidadUpdateRequest request) {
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
  }

  @Override
  public void deleteById(Long entidadId) {
    EntidadBeneficiaria entidad = entidadBeneficiariaRepositorio.findById(entidadId);
    this.entidadBeneficiariaRepositorio.delete(entidad);
  }
}
