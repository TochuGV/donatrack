package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import static ar.edu.utn.frba.ddsi.donaciones.utils.filtros.NecesidadEspecificaciones.conEntidad;
import static ar.edu.utn.frba.ddsi.donaciones.utils.filtros.NecesidadEspecificaciones.noEsRecurrenteVencida;

import ar.edu.utn.frba.ddsi.common.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.common.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.clients.GeoCodingClient;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.*;
import ar.edu.utn.frba.ddsi.donaciones.dto.usuario.VinculoUsuarioRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadResponse;
import ar.edu.utn.frba.ddsi.donaciones.events.DonacionesEventPublisher;
import ar.edu.utn.frba.ddsi.donaciones.mappers.DonacionMapper;
import ar.edu.utn.frba.ddsi.donaciones.mappers.EntidadBeneficiariaMapper;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.Foto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.representante.Representante;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.DonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.NecesidadRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.EntidadBeneficiariaService;
import ar.edu.utn.frba.ddsi.donaciones.utils.filtros.FiltrosNecesidades;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class EntidadBeneficiariaServiceImpl implements EntidadBeneficiariaService {
  private final EntidadBeneficiariaRepository entidadBeneficiariaRepository;
  private final NecesidadRepository necesidadRepository;
  private final DonacionRepository donacionRepository;
  private final EntidadBeneficiariaMapper mapper;
  private final DonacionMapper donacionMapper;
  private final GeoCodingClient clienteUbicacion;
  private final DonacionesEventPublisher eventPublisher;
  private final MeterRegistry meterRegistry;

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
  @Transactional(readOnly = true)
  public List<EntidadBeneficiariaResumenResponse> findAllResumen() {
    return this.entidadBeneficiariaRepository.findAll(Sort.by(Sort.Direction.ASC, "razonSocial"))
        .stream()
        .map(this.mapper::toResumenResponse)
        .toList();
  }

  @Override
  @Transactional(readOnly = true)
  public Slice<DonacionRecibidaResponse> findDonacionesRecibidasById(Long id, Pageable pageable) {
    if (!this.entidadBeneficiariaRepository.existsById(id)) {
      throw new ResourceNotFoundException("No se encontró a ninguna entidad beneficiaria con el ID: " + id);
    }

    int pageNumber = pageable != null ? Math.max(0, pageable.getPageNumber()) : 0;
    int pageSize = pageable != null ? Math.clamp(pageable.getPageSize(), 1, 20) : 5;

    return this.donacionRepository.findByEntidadBeneficiariaIdAndEstadoActual(
        id,
        EstadoDonacion.ENTREGADA,
        PageRequest.of(pageNumber, pageSize)
    ).map(this.donacionMapper::toDonacionRecibidaResponse);
  }

  @Override
  public Page<NecesidadResponse> findNecesidadesById(Long id, Pageable pageable) {
    FiltrosNecesidades filtros = new FiltrosNecesidades();
    filtros.setEntidadId(id);
    Specification<Necesidad> spec = Specification
        .where(conEntidad(filtros.getEntidadId()))
        .and(noEsRecurrenteVencida());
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
    this.meterRegistry.counter("donatrack.entidades.creadas").increment();
    log.info("Entidad beneficiaria creada | entidadId={} razonSocial={}", entidad.getId(), entidad.getRazonSocial());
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
    if(request.foto() != null)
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
    log.info("Usuario vinculado a entidad beneficiaria | entidadId={} usuarioId={}", id, request.usuarioId());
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
