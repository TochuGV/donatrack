package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import static ar.edu.utn.frba.ddsi.donaciones.utils.filtros.NecesidadEspecificaciones.conEntidad;

import ar.edu.utn.frba.ddsi.donaciones.clients.GeoCodingClient;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.*;
import ar.edu.utn.frba.ddsi.donaciones.dto.usuario.VinculoUsuarioRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadResponse;
import ar.edu.utn.frba.ddsi.donaciones.events.DonacionesEventMapper;
import ar.edu.utn.frba.ddsi.donaciones.events.DonacionesEventPublisher;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.mappers.EntidadBeneficiariaMapper;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.Foto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.representante.Representante;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.NecesidadRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.EntidadBeneficiariaService;
import ar.edu.utn.frba.ddsi.donaciones.utils.filtros.FiltrosNecesidades;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EntidadBeneficiariaServiceImpl implements EntidadBeneficiariaService {
  private final EntidadBeneficiariaRepository entidadBeneficiariaRepository;
  private final NecesidadRepository necesidadRepository;
  private final EntidadBeneficiariaMapper mapper;
  private final GeoCodingClient clienteUbicacion;
  private final DonacionesEventPublisher eventPublisher;
  private final DonacionesEventMapper eventMapper;

  @Override
  public Page<EntidadBeneficiariaResponse> findAll(Pageable pageable) {
    return entidadBeneficiariaRepository.findAll(pageable).map(this.mapper::toResponse);
  }

  @Override
  public Page<EntidadBeneficiariaResponse>  findAllByRazonSocial(String razonSocial, Pageable pageable) {
    return entidadBeneficiariaRepository.findByRazonSocialContainingIgnoreCase(razonSocial, pageable)
        .map(this.mapper::toResponse);
  }

  @Override
  public Page<NecesidadResponse> findNecesidadesById(Long id, Pageable pageable) {
    FiltrosNecesidades filtros = new FiltrosNecesidades();
    filtros.setEntidadId(id);
    Specification<Necesidad> spec = Specification
        .where(conEntidad(filtros.getEntidadId()));
    return this.necesidadRepository.findAll(spec, pageable).map(this.mapper::toResponse);
  }

  @Override
  public EntidadBeneficiariaResponse findById(Long id) {
    return this.mapper.toResponse(buscarPorId(id));
  }

  @Override
  @Transactional(readOnly = true)
  public EntidadBeneficiariaResponse findByUserId(Long id) {
    return this.mapper.toResponse(this.entidadBeneficiariaRepository.findByUsuarioId(id)
      .orElseThrow(() -> new ResourceNotFoundException("No se encontró una persona humana con el userId: " + id))
    );
  }

  @Override
  public EntidadBeneficiariaResponse create(EntidadBeneficiariaCreateRequest request) {
    UbicacionDTO ubicacionDTO = clienteUbicacion.obtenerCoordenadas(request.direccion());
    if (ubicacionDTO == null)
      throw new BusinessException("No se pudo determinar la ubicación geográfica para la dirección indicada");
    EntidadBeneficiaria entidad = this.mapper.toEntity(request, ubicacionDTO);
    entidadBeneficiariaRepository.save(entidad);
    return this.mapper.toResponse(entidad);
  }

  // Para evitar hacer dos metodos parecidos, tanto para borrar representantes o para agregarlos, decidimos que la lista de representantes de la entidad sea pisada por la nueva.
  @Override
  public EntidadBeneficiariaResponse update(Long id, EntidadBeneficiariaUpdateRequest request) {
    EntidadBeneficiaria entidad = this.buscarPorId(id);

    UbicacionDTO ubicacionDTO = clienteUbicacion.obtenerCoordenadas(request.direccion());
    if (ubicacionDTO == null) {
      throw new BusinessException("No se pudo determinar la ubicación geográfica para la dirección indicada");
    }

    entidad.setRazonSocial(request.razonSocial());
    entidad.setDescripcion(request.descripcion());
    entidad.setDireccion(this.mapper.toEntity(request.direccion(), ubicacionDTO));
    entidad.cambiarTelefono(request.telefono());
    entidad.setFoto(new Foto(request.foto().url(), request.foto().descripcion()));
    this.actualizarRepresentantes(entidad, request.representantes());
    entidadBeneficiariaRepository.save(entidad);
    return this.mapper.toResponse(entidad);
  }

  @Override
  @Transactional
  public EntidadBeneficiariaResponse vincularUsuario(Long id, VinculoUsuarioRequest request) {
    EntidadBeneficiaria entidad = this.buscarPorId(id);
    entidad.vincularUsuario(request.usuarioId());
    this.entidadBeneficiariaRepository.save(entidad);
    this.eventPublisher.publicarNotificacionBienvenida(entidad, request);
    return this.mapper.toResponse(entidad);
  }

  public void delete(Long id) {
    EntidadBeneficiaria entidad = this.buscarPorId(id);
    this.necesidadRepository.deleteByEntidadBeneficiaria_Id(id);
    this.entidadBeneficiariaRepository.delete(entidad);
  }

  private EntidadBeneficiaria buscarPorId(Long id) {
    return this.entidadBeneficiariaRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("No se encontró a ninguna entidad beneficiaria con el ID: " + id));
  }

  private void actualizarRepresentantes(EntidadBeneficiaria entidad, List<RepresentanteDTO> representantes) {
    List<Representante> nuevosRepresentantes = representantes.stream().map(this.mapper::toEntity).toList();
    entidad.reemplazarRepresentantes(nuevosRepresentantes);
  }
}
