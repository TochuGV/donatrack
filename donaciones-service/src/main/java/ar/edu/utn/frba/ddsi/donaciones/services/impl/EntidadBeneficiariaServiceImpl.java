package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.EntidadBeneficiariaCreateRequestDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.EntidadBeneficiariaResponseDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.EntidadBeneficiariaUpdateRequestDTO;
import ar.edu.utn.frba.ddsi.donaciones.mappers.EntidadBeneficiariaMapper;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.representante.Representante;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.NecesidadRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.EntidadBeneficiariaService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EntidadBeneficiariaServiceImpl implements EntidadBeneficiariaService {
  private final EntidadBeneficiariaRepository entidadBeneficiariaRepository;
  private final NecesidadRepository necesidadRepository;
  private final EntidadBeneficiariaMapper mapper;

  public EntidadBeneficiariaServiceImpl(EntidadBeneficiariaRepository entidadBeneficiariaRepository, NecesidadRepository necesidadRepository, EntidadBeneficiariaMapper mapper) {
    this.entidadBeneficiariaRepository = entidadBeneficiariaRepository;
    this.necesidadRepository = necesidadRepository;
    this.mapper = mapper;
  }

  @Override
  public List<EntidadBeneficiariaResponseDTO> findAll() {
    return entidadBeneficiariaRepository.findAll().stream().map(this.mapper::toResponse).toList();
  }

  @Override
  public EntidadBeneficiariaResponseDTO findById(Long id) {
    return this.mapper.toResponse(buscarPorId(id));
  }

  @Override
  public EntidadBeneficiariaResponseDTO create(EntidadBeneficiariaCreateRequestDTO request) {
    EntidadBeneficiaria entidad = this.mapper.toEntity(request);
    entidadBeneficiariaRepository.save(entidad);
    return this.mapper.toResponse(entidad);
  }

  // Para evitar hacer dos metodos parecidos, tanto para borrar representantes o para agregarlos
  // decidimos que la lista de representantes de la entidad sea pisada por la nueva.
  @Override
  public EntidadBeneficiariaResponseDTO update(Long entidadId, EntidadBeneficiariaUpdateRequestDTO request) {

    EntidadBeneficiaria entidad = this.buscarPorId(entidadId);

    if (request.representantes() != null) {
      List<Representante> representantes = request.representantes().stream().map(this.mapper::toEntity).toList();
      entidad.reemplazarRepresentantes(representantes);
    }

    if (request.telefono() != null) {
      entidad.cambiarTelefono(request.telefono());
    }

    entidadBeneficiariaRepository.save(entidad);
    return this.mapper.toResponse(entidad);

  }

  //  sin este metodo no puedo buscar en el repo, porque findById del repo me puede no retornar nada
  //  y aca se tira la excepcion en ese caso
  private EntidadBeneficiaria buscarPorId(Long id) {
    return this.entidadBeneficiariaRepository.findById(id)
        .orElseThrow(() -> new IllegalArgumentException("No se encontró a ninguna Entidad con el ID: " + id));
  }

  @Override
  public void delete(Long id) {
    EntidadBeneficiaria entidad = this.buscarPorId(id);
    this.entidadBeneficiariaRepository.delete(entidad);
  }
}
