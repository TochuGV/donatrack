package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.common.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.common.exceptions.ConflictException;
import ar.edu.utn.frba.ddsi.common.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.clients.GeoCodingClient;
import ar.edu.utn.frba.ddsi.donaciones.clients.IncentivosGrpcClient;
import ar.edu.utn.frba.ddsi.donaciones.clients.IncentivosRestClient;
import ar.edu.utn.frba.ddsi.donaciones.dto.donantes.DonanteActivacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.UbicacionDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante.MedioContactoDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaJuridica.PersonaJuridicaCreateRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaJuridica.PersonaJuridicaImportadaRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaJuridica.PersonaJuridicaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaJuridica.PersonaJuridicaUpdateRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.RepresentanteDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.usuario.VinculoUsuarioRequest;
import ar.edu.utn.frba.ddsi.donaciones.events.DonacionesEventPublisher;
import ar.edu.utn.frba.ddsi.donaciones.mappers.PersonaJuridicaMapper;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.documento.Documento;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.medioContacto.MedioContacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaJuridica.PersonaJuridica;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.representante.Representante;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.PersonaJuridicaRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.PersonaJuridicaService;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class PersonaJuridicaServiceImpl implements PersonaJuridicaService {
  private final PersonaJuridicaRepository repository;
  private final PersonaJuridicaMapper mapper;
  private final IncentivosRestClient client;
  private final IncentivosGrpcClient incentivosGrpcClient;
  private final GeoCodingClient clienteUbicacion;
  private final DonacionesEventPublisher eventPublisher;
  private final MeterRegistry meterRegistry;

  @Override
  @Transactional(readOnly = true)
  public DonanteActivacionResponse buscarParaActivacion(String contacto) {
    if (contacto == null || contacto.isBlank()) {
      return this.mapper.toActivacionResponse(null);
    }

    String contactoLimpio = contacto.trim();
    PersonaJuridica persona = this.buscarPorContacto(contactoLimpio).orElse(null);
    if (persona == null) {
      log.debug("Búsqueda de activación sin resultados | tipoDonante=JURIDICA");
    }

    return this.mapper.toActivacionResponse(persona);
  }

  @Override
  @Transactional(readOnly = true)
  public List<PersonaJuridicaResponse> findAll() {
    return this.repository.findAll().stream().map(this.mapper::toResponse).toList();
  }

  @Override
  @Transactional(readOnly = true)
  public List<PersonaJuridicaResponse> buscar(String q) {
    if (q == null || q.isBlank()) {
      return this.repository.findTop10ByOrderByIdAsc().stream()
          .map(this.mapper::toResponse)
          .toList();
    }
    String termino = q.trim();
    return this.repository
        .buscarTop10(termino, PageRequest.of(0, 10))
        .stream()
        .map(this.mapper::toResponse)
        .toList();
  }

  @Override
  @Transactional(readOnly = true)
  public PersonaJuridicaResponse findById(Long id) {
    return this.mapper.toResponse(this.buscarPorId(id));
  }

  @Override
  @Transactional(readOnly = true)
  public PersonaJuridicaResponse findByUserId(Long id) {
    return this.mapper.toResponse(this.repository.findByUsuarioId(id).orElseThrow(
      () -> new ResourceNotFoundException("No se encontro una persona juridica con el userId: " + id))
    );
  }

  @Override
  @Transactional //implica escritura e integracion con servicio externo
  public PersonaJuridicaResponse create(PersonaJuridicaCreateRequest request) {
    UbicacionDTO ubicacionDTO = null;
    if (request.direccion() != null && request.direccion().calle() != null && !request.direccion().calle().isBlank()) {
      ubicacionDTO = clienteUbicacion.obtenerCoordenadas(request.direccion());
      if (ubicacionDTO == null) {
        throw new BusinessException("No se pudo determinar la ubicación geográfica para la dirección indicada");
      }
    }
    PersonaJuridica persona = this.mapper.toEntity(request, ubicacionDTO);
    this.validarContactosUnicos(persona.obtenerMediosContacto(), null);
    PersonaJuridicaResponse responseJuridica = this.mapper.toResponse(this.repository.save(persona));
    incentivosGrpcClient.enviarDonante(this.mapper.toDTO(persona));
    this.meterRegistry.counter("donatrack.donantes.creados", "tipo", "JURIDICA", "origen", "MANUAL").increment();
    log.info("Donante creado | donanteId={} tipo=JURIDICA origen=MANUAL", persona.getId());
    return responseJuridica;
  }

  @Override
  @Transactional
  public PersonaJuridicaResponse update(Long id, PersonaJuridicaUpdateRequest request) {
    PersonaJuridica persona = this.buscarPorId(id);
    UbicacionDTO ubicacionDTO = null;
    if (request.direccion() != null && request.direccion().calle() != null && !request.direccion().calle().isBlank()) {
      ubicacionDTO = clienteUbicacion.obtenerCoordenadas(request.direccion());
      if (ubicacionDTO == null) {
        throw new BusinessException("No se pudo determinar la ubicación geográfica para la dirección indicada");
      }
    }
    persona.setDireccion(this.mapper.toEntity(request.direccion(), ubicacionDTO));
    persona.setRubro(this.mapper.toEntity(request.rubro()));
    if (request.tipoOrganizacion() != null && !request.tipoOrganizacion().isBlank()) {
      persona.setTipo(ar.edu.utn.frba.ddsi.donaciones.models.entities.personaJuridica.TipoPersonaJuridica.valueOf(request.tipoOrganizacion().trim().toUpperCase()));
    }
    this.actualizarContactos(persona, request.contactos(), id);
    this.actualizarRepresentantes(persona, request.representantes());
    this.repository.save(persona);
    this.sincronizarConIncentivos(persona);
    return this.mapper.toResponse(persona);
  }

  @Override
  @Transactional
  public PersonaJuridicaResponse procesarDonanteImportado(PersonaJuridicaImportadaRequest request, Long importacionId) {
    String email = request.contactos().stream()
            .filter(c -> c.tipo().equalsIgnoreCase("CORREO"))
            .map(MedioContactoDTO::valor)
            .findFirst()
            .orElse(null);

    if (email == null || email.isBlank()) throw new BusinessException("El donante a importar no tiene un correo válido.");

    Documento documento = request.documento() != null ? this.mapper.toEntity(request.documento()) : null;

    Optional<PersonaJuridica> donanteExistente = Optional.empty();
    if (documento != null) {
      donanteExistente = this.repository.findByDocumento_TipoAndDocumento_Valor(documento.getTipo(), documento.getValor());
    }
    if (donanteExistente.isEmpty()) {
      donanteExistente = this.repository.findByMedioContacto(email);
    }

    if (donanteExistente.isPresent()) {
      PersonaJuridica persona = donanteExistente.get();
      if (request.razonSocial() != null && !request.razonSocial().isBlank()) persona.setRazonSocial(request.razonSocial());
      if (documento != null) persona.setDocumento(documento);
      if (importacionId != null) persona.setImportacionId(importacionId);
      this.actualizarContactosDesdeImportacion(persona, request.contactos(), persona.getId());
      PersonaJuridica guardada = this.repository.save(persona);
      this.sincronizarConIncentivos(guardada);
      return this.mapper.toResponse(guardada);
    } else {
      PersonaJuridica nuevaPersona = this.mapper.toEntity(request);
      if (importacionId != null) nuevaPersona.setImportacionId(importacionId);
      this.validarContactosUnicos(nuevaPersona.obtenerMediosContacto(), null);
      PersonaJuridicaResponse response = this.mapper.toResponse(this.repository.save(nuevaPersona));
      this.meterRegistry.counter("donatrack.donantes.creados", "tipo", "JURIDICA", "origen", "IMPORTACION").increment();
      try {
        incentivosGrpcClient.enviarDonante(this.mapper.toDTO(nuevaPersona));
      } catch (Exception e) {
        log.debug("No se pudo sincronizar donante importado con incentivos | donanteId={} tipo=JURIDICA mensaje={}",
            nuevaPersona.getId(), e.getMessage());
      }
      return response;
    }
  }

  @Override
  @Transactional
  public PersonaJuridicaResponse vincularUsuario(Long id, VinculoUsuarioRequest request) {
    PersonaJuridica persona = this.buscarPorId(id);
    persona.vincularUsuario(request.usuarioId());
    this.repository.save(persona);
    this.eventPublisher.publicarNotificacionBienvenida(persona, request);
    log.info("Usuario vinculado a donante | donanteId={} tipo=JURIDICA usuarioId={}", id, request.usuarioId());
    return this.mapper.toResponse(persona);
  }

  @Override
  public void delete(Long id){
    PersonaJuridica persona = this.buscarPorId(id);
    this.repository.delete(persona);
  }

  private Optional<PersonaJuridica> buscarPorContacto(String contacto) {
    Optional<PersonaJuridica> encontrado = this.repository.findByMedioContacto(contacto);
    if (encontrado.isPresent()) {
      return encontrado;
    }
    String digitos = contacto.replaceAll("[^0-9]", "");
    return this.repository.findAll().stream()
        .filter(pj -> pj.obtenerMediosContacto().stream().anyMatch(m ->
            (m.getValor() != null && m.getValor().trim().equalsIgnoreCase(contacto))
            || (digitos.length() >= 6 && coincideTelefono(m, digitos))
        ))
        .findFirst();
  }

  private boolean coincideTelefono(MedioContacto medio, String digitosBuscados) {
    String mDigitos = medio.getValor() != null ? medio.getValor().replaceAll("[^0-9]", "") : "";
    return !mDigitos.isBlank() && (mDigitos.endsWith(digitosBuscados) || digitosBuscados.endsWith(mDigitos));
  }

  private PersonaJuridica buscarPorId(Long id) {
    return this.repository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("No se encontró a ninguna persona juridica con el ID: " + id));
  }

  private void validarContactosUnicos(List<MedioContacto> contactos, Long id) {
    contactos.forEach(medio -> {
      this.repository.findAllByMedioContacto(medio.getValor()).forEach(donanteExistente -> {
        if (!donanteExistente.getId().equals(id)) {
          throw new ConflictException("El medio de contacto '" + medio.getValor() + "' ya se encuentra registrado.");
        }
      });
    });
  }

  private void actualizarRepresentantes(PersonaJuridica persona, List<RepresentanteDTO> request) {
    List<Representante> actuales = new ArrayList<>(persona.obtenerRepresentantes());
    Set<Long> idsConservados = new HashSet<>();

    for (RepresentanteDTO representanteDTO : request) {
      if (representanteDTO.id() == null) {
        // Los DTOs sin ID son representantes nuevos; no deben buscarse entre los actuales.
        Representante nuevo = this.mapper.toEntityRepresentantes(List.of(representanteDTO)).getFirst();
        persona.agregarRepresentante(nuevo);
        continue;
      }

      if (!idsConservados.add(representanteDTO.id())) {
        throw new BusinessException("No se puede repetir el representante en la actualización.");
      }
      Representante existente = actuales.stream()
          .filter(representante -> representante.getId().equals(representanteDTO.id()))
          .findFirst()
          .orElseThrow(() -> new BusinessException("El representante indicado no pertenece a esta organización."));
      existente.actualizarMedioContacto(this.mapper.toEntity(representanteDTO.medioDeContacto()));
    }

    actuales.stream()
        .filter(representante -> !idsConservados.contains(representante.getId()))
        .forEach(persona::eliminarRepresentante);
  }

  private void actualizarContactos(PersonaJuridica persona, List<MedioContactoDTO> contactosDTO, Long id) {
    if (contactosDTO != null && !contactosDTO.isEmpty()) {
      List<MedioContacto> nuevosContactos = this.mapper.toEntityContactos(contactosDTO);
      this.validarContactosUnicos(nuevosContactos, id);
      persona.reemplazarMediosContacto(nuevosContactos);
    }
  }

  private void actualizarContactosDesdeImportacion(PersonaJuridica persona, List<MedioContactoDTO> contactosDTO, Long id) {
    if (contactosDTO != null && !contactosDTO.isEmpty()) {
      List<MedioContacto> nuevosContactos = this.mapper.toEntityContactos(contactosDTO);
      this.validarContactosUnicos(nuevosContactos, id);
      persona.actualizarMediosContactoDesdeImportacion(nuevosContactos);
    }
  }

  private void sincronizarConIncentivos(PersonaJuridica persona) {
    try {
      this.incentivosGrpcClient.enviarDonante(this.mapper.toDTO(persona));
    } catch (Exception e) {
      log.warn("No se pudo sincronizar actualización de donante con incentivos | donanteId={} tipo=JURIDICA mensaje={}",
          persona.getId(), e.getMessage());
    }
  }
}
