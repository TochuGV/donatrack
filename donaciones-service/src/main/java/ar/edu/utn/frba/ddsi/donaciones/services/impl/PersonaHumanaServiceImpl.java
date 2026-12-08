package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.common.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.common.exceptions.ConflictException;
import ar.edu.utn.frba.ddsi.common.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.clients.GeoCodingClient;
import ar.edu.utn.frba.ddsi.donaciones.clients.IncentivosGrpcClient;
import ar.edu.utn.frba.ddsi.donaciones.clients.IncentivosRestClient;
import ar.edu.utn.frba.ddsi.donaciones.dto.donantes.DonanteActivacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.UbicacionDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaHumana.MedioContactoHumanoDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaHumana.PersonaHumanaCreateRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaHumana.PersonaHumanaImportadaRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaHumana.PersonaHumanaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaHumana.PersonaHumanaUpdateRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.usuario.VinculoUsuarioRequest;
import ar.edu.utn.frba.ddsi.donaciones.events.DonacionesEventPublisher;
import ar.edu.utn.frba.ddsi.donaciones.mappers.PersonaHumanaMapper;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.documento.Documento;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.medioContacto.MedioContacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaHumana.PersonaHumana;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.PersonaHumanaRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.PersonaHumanaService;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class PersonaHumanaServiceImpl implements PersonaHumanaService {
  private final PersonaHumanaRepository repository;
  private final PersonaHumanaMapper mapper;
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
    PersonaHumana persona = this.buscarPorContacto(contactoLimpio).orElse(null);
    if (persona == null) {
      log.debug("Búsqueda de activación sin resultados | tipoDonante=HUMANA");
    }

    return this.mapper.toActivacionResponse(persona);
  }

  @Override
  @Transactional(readOnly = true)
  public List<PersonaHumanaResponse> findAll() {
    return this.repository.findAll().stream().map(this.mapper::toResponse).toList();
  }

  @Override
  @Transactional(readOnly = true)
  public List<PersonaHumanaResponse> buscar(String q) {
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
  public PersonaHumanaResponse findById(Long id) {
    return this.mapper.toResponse(this.buscarPorId(id));
  }

  @Override
  @Transactional(readOnly = true)
  public PersonaHumanaResponse findByUserId(Long id) {
    return this.mapper.toResponse(this.repository.findByUsuarioId(id).orElseThrow(
      () -> new ResourceNotFoundException("No se encontro una persona humana con el userId: " + id))
    );
  }

  @Override
  @Transactional //implica escritura e integracion con servicio externo
  public PersonaHumanaResponse create(PersonaHumanaCreateRequest request) {
    UbicacionDTO ubicacionDTO = null;
    if (request.direccion() != null && request.direccion().calle() != null && !request.direccion().calle().isBlank()) {
      ubicacionDTO = clienteUbicacion.obtenerCoordenadas(request.direccion());
      if (ubicacionDTO == null) {
        throw new BusinessException("No se pudo determinar la ubicación geográfica para la dirección indicada");
      }
    }
    PersonaHumana persona = this.mapper.toEntity(request, ubicacionDTO);
    this.validarContactosUnicos(persona.obtenerMediosContacto(), null);
    PersonaHumanaResponse responseHumana = this.mapper.toResponse(this.repository.save(persona));
    incentivosGrpcClient.enviarDonante(this.mapper.toDTO(persona));
    this.meterRegistry.counter("donatrack.donantes.creados", "tipo", "HUMANA", "origen", "MANUAL").increment();
    log.info("Donante creado | donanteId={} tipo=HUMANA origen=MANUAL", persona.getId());
    return responseHumana;
  }

  @Override
  @Transactional
  public PersonaHumanaResponse update(Long id, PersonaHumanaUpdateRequest request) {
    PersonaHumana persona = this.buscarPorId(id);
    UbicacionDTO ubicacionDTO = null;
    if (request.direccion() != null && request.direccion().calle() != null && !request.direccion().calle().isBlank()) {
      ubicacionDTO = clienteUbicacion.obtenerCoordenadas(request.direccion());
      if (ubicacionDTO == null) {
        throw new BusinessException("No se pudo determinar la ubicación geográfica para la dirección indicada");
      }
    }
    persona.setDireccion(this.mapper.toEntity(request.direccion(), ubicacionDTO));
    if (request.genero() != null && !request.genero().isBlank()) {
      persona.setGenero(ar.edu.utn.frba.ddsi.donaciones.models.entities.personaHumana.Genero.valueOf(request.genero().trim().toUpperCase()));
    }
    if (request.fechaNacimiento() != null) {
      persona.setFechaNacimiento(request.fechaNacimiento());
    }
    this.actualizarContactos(persona, request.contactos(), id);
    this.repository.save(persona);
    this.sincronizarConIncentivos(persona);
    return this.mapper.toResponse(persona);
  }

  @Override
  @Transactional
  public PersonaHumanaResponse procesarDonanteImportado(PersonaHumanaImportadaRequest request, Long importacionId) {
    String email = request.contactos().stream()
            .filter(c -> c.tipo().equalsIgnoreCase("CORREO"))
            .map(MedioContactoHumanoDTO::valor)
            .findFirst()
            .orElse(null);

    if (email == null || email.isBlank()) throw new IllegalArgumentException("El donante a importar no tiene un correo válido.");

    Documento documento = request.documento() != null ? this.mapper.toEntity(request.documento()) : null;

    Optional<PersonaHumana> donanteExistente = Optional.empty();
    if (documento != null) {
      donanteExistente = this.repository.findByDocumento_TipoAndDocumento_Valor(documento.getTipo(), documento.getValor());
    }
    if (donanteExistente.isEmpty()) {
      donanteExistente = this.repository.findByMedioContacto(email);
    }

    if (donanteExistente.isPresent()) {
      PersonaHumana persona = donanteExistente.get();

      if (request.nombre() != null && !request.nombre().isBlank()) persona.setNombre(request.nombre());
      if (request.apellido() != null && !request.apellido().isBlank()) persona.setApellido(request.apellido());
      if (documento != null) persona.setDocumento(documento);
      if (importacionId != null) persona.setImportacionId(importacionId);

      this.actualizarContactosDesdeImportacion(persona, request.contactos(), persona.getId());
      PersonaHumana guardada = this.repository.save(persona);
      this.sincronizarConIncentivos(guardada);
      return this.mapper.toResponse(guardada);
    } else {
      PersonaHumana nuevaPersona = this.mapper.toEntity(request);
      if (importacionId != null) nuevaPersona.setImportacionId(importacionId);
      this.validarContactosUnicos(nuevaPersona.obtenerMediosContacto(), null);
      PersonaHumanaResponse response = this.mapper.toResponse(this.repository.save(nuevaPersona));
      this.meterRegistry.counter("donatrack.donantes.creados", "tipo", "HUMANA", "origen", "IMPORTACION").increment();
      try {
        incentivosGrpcClient.enviarDonante(this.mapper.toDTO(nuevaPersona));
      } catch (Exception e) {
        log.debug("No se pudo sincronizar donante importado con incentivos | donanteId={} tipo=HUMANA mensaje={}",
            nuevaPersona.getId(), e.getMessage());
      }
      return response;
    }
  }

  @Override
  @Transactional
  public PersonaHumanaResponse vincularUsuario(Long id, VinculoUsuarioRequest request) {
    PersonaHumana persona = this.buscarPorId(id);
    persona.vincularUsuario(request.usuarioId());
    this.repository.save(persona);
    this.eventPublisher.publicarNotificacionBienvenida(persona, request);
    log.info("Usuario vinculado a donante | donanteId={} tipo=HUMANA usuarioId={}", id, request.usuarioId());
    return this.mapper.toResponse(persona);
  }

  @Override
  public void delete(Long id){
    PersonaHumana persona = this.buscarPorId(id);
    this.repository.delete(persona);
  }

  private Optional<PersonaHumana> buscarPorContacto(String contacto) {
    Optional<PersonaHumana> encontrado = this.repository.findByMedioContacto(contacto);
    if (encontrado.isPresent()) {
      return encontrado;
    }
    String digitos = contacto.replaceAll("[^0-9]", "");
    return this.repository.findAll().stream()
        .filter(ph -> ph.obtenerMediosContacto().stream().anyMatch(m ->
            (m.getValor() != null && m.getValor().trim().equalsIgnoreCase(contacto))
            || (digitos.length() >= 6 && coincideTelefono(m, digitos))
        ))
        .findFirst();
  }

  private boolean coincideTelefono(MedioContacto medio, String digitosBuscados) {
    String mDigitos = medio.getValor() != null ? medio.getValor().replaceAll("[^0-9]", "") : "";
    return !mDigitos.isBlank() && (mDigitos.endsWith(digitosBuscados) || digitosBuscados.endsWith(mDigitos));
  }

  private PersonaHumana buscarPorId(Long id) {
    return this.repository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("No se encontró a ninguna persona humana con el ID: " + id));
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

  private void actualizarContactos(PersonaHumana persona, List<MedioContactoHumanoDTO> contactosDTO, Long id) {
    if (contactosDTO != null && !contactosDTO.isEmpty()) {
      List<MedioContacto> nuevosContactos = this.mapper.toEntity(contactosDTO);
      this.validarContactosUnicos(nuevosContactos, id);
      persona.reemplazarMediosContacto(nuevosContactos);
    }
  }

  private void actualizarContactosDesdeImportacion(PersonaHumana persona, List<MedioContactoHumanoDTO> contactosDTO, Long id) {
    if (contactosDTO != null && !contactosDTO.isEmpty()) {
      List<MedioContacto> nuevosContactos = this.mapper.toEntity(contactosDTO);
      this.validarContactosUnicos(nuevosContactos, id);
      persona.actualizarMediosContactoDesdeImportacion(nuevosContactos);
    }
  }

  private void sincronizarConIncentivos(PersonaHumana persona) {
    try {
      this.incentivosGrpcClient.enviarDonante(this.mapper.toDTO(persona));
    } catch (Exception e) {
      log.warn("No se pudo sincronizar actualización de donante con incentivos | donanteId={} tipo=HUMANA mensaje={}",
          persona.getId(), e.getMessage());
    }
  }
}
