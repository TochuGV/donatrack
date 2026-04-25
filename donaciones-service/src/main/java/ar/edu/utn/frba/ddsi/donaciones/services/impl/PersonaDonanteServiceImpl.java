package ar.edu.utn.frba.ddsi.donaciones.services.impl;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante.*;
import ar.edu.utn.frba.ddsi.donaciones.mappers.PersonaDonanteMapper;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.medioContacto.MedioContacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.medioContacto.TipoMedioContacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.*;
import ar.edu.utn.frba.ddsi.donaciones.services.PersonaDonanteService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class PersonaDonanteServiceImpl implements PersonaDonanteService {
  private List<PersonaDonante> donantesGuardados = new ArrayList<>(); // Simulacion de almacenamiento, para simular validaciones
  private final AtomicLong idGenerator = new AtomicLong(1); // Simulación de identificadores autoincrementales para cada donante.
  private final PersonaDonanteMapper personaDonanteMapper;

  public PersonaDonanteServiceImpl(PersonaDonanteMapper personaDonanteMapper) {
    this.personaDonanteMapper = personaDonanteMapper;
  }

  @Override
  public List<DonanteResponseDTO> obtenerTodos() {
    return donantesGuardados.stream().map(this::toResponse).toList();
    // En el futuro, esta lista no va a existir en este archivo.
    // Se va a reemplazar por un  del repositorio apropiado.
  }

  @Override
  public DonanteResponseDTO obtenerPorId(Long id) {
    return toResponse(buscarPorId(id));
  }

  // Averiguar si existe alguna forma de modularizar estos dos métodos siguientes.

  @Override
  public DonanteResponseDTO crearHumana(HumanaCreateRequestDTO request) {
    PersonaHumana humana = toEntity(request);
    humana.asignarId(idGenerator.getAndIncrement()); // Por ahora...
    validarContactosUnicos(humana.getListaMediosContacto(), null); // ??
    this.donantesGuardados.add(humana);
    return toResponse(humana);
  }

  @Override
  public DonanteResponseDTO crearJuridica(JuridicaCreateRequestDTO request) {
    PersonaJuridica juridica = toEntity(request);
    juridica.asignarId(idGenerator.getAndIncrement()); // Por ahora...
    validarContactosUnicos(juridica.getListaMediosContacto(), null); // ??
    this.donantesGuardados.add(juridica);
    return toResponse(juridica);
  }

  @Override
  public DonanteResponseDTO actualizarPorId(Long id, DonanteUpdateRequestDTO request) {
    PersonaDonante donante = buscarPorId(id);

    actualizarDonanteSegunTipo(donante, request);

    if (request.contactos() != null && !request.contactos().isEmpty()) {
      MedioContacto[] contactos = request.contactos().stream()
              .map(c -> new MedioContacto(c.valor(), TipoMedioContacto.valueOf(c.tipo())))
              .toArray(MedioContacto[]::new); // Toda esta lógica se repite 3 veces.

      validarContactosUnicos(Arrays.asList(contactos), id);
      donante.reemplazarMediosContacto(contactos);
    }

    return toResponse(donante);
  }

  @Override
  public void darDeBajaPorId(Long id) {
    PersonaDonante donante = buscarPorId(id);
    this.donantesGuardados.remove(donante); // Lógica a reemplazar en el futuro.
  }

  private DonanteResponseDTO toResponse(PersonaDonante donante) {
    String nombreAMostrar;
    String contactoPrincipal;

    if (donante instanceof PersonaHumana h) {
      nombreAMostrar = h.getNombre() + " " + h.getApellido();
      contactoPrincipal = h.getMedioContactoPreferido().getValor();
    } else if (donante instanceof PersonaJuridica j){
      nombreAMostrar = j.getRazonSocial();
      contactoPrincipal = j.getListaMediosContacto().getFirst().getValor();
      // Se toma el primer medio de contacto, se podría tomar uno al azar, pero el enunciado no menciona nada.
    } else {
      throw new IllegalStateException("Tipo de donante desconocido");
    }

    return new DonanteResponseDTO(
            donante.getId(),
            nombreAMostrar,
            donante.getDocumento().getValor(),
            contactoPrincipal,
            (donante instanceof PersonaHumana) ? "HUMANA" : "JURÍDICA"
    );
  }

  private PersonaHumana toEntity(HumanaCreateRequestDTO request) {
    Documento documento = new Documento(
            TipoDocumento.valueOf(request.tipoDocumento()),
            request.numeroDocumento()
    );

    MedioContacto[] contactos = request.contactos().stream()
            .map(c -> new MedioContacto(c.valor(), TipoMedioContacto.valueOf(c.tipo())))
            .toArray(MedioContacto[]::new);
    // 'valueOf' sirve para 'enum'.
    // Su función es convertir una cadena de texto en una instancia del 'enum'.

    return new PersonaHumana(request.nombre(), request.apellido(), documento, contactos);
  }

  private PersonaJuridica toEntity(JuridicaCreateRequestDTO request) {
    Documento documento = new Documento(
            TipoDocumento.valueOf(request.tipoDocumento()),
            request.numeroDocumento()
    );

    MedioContacto[] contactos = request.contactos().stream()
            .map(c -> new MedioContacto(c.valor(), TipoMedioContacto.valueOf(c.tipo())))
            .toArray(MedioContacto[]::new);

    return new PersonaJuridica(request.razonSocial(), documento, contactos);
  }

  private PersonaDonante buscarPorId(Long id) {
    return donantesGuardados.stream()
            .filter(d -> d.getId().equals(id))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("No se encontró a ningún donante con el ID: " + id));
  }

  private PersonaDonante buscarPorMedioContacto(String valor) {
    return donantesGuardados.stream()
            .filter(donante -> donante.getListaMediosContacto().stream()
                    .anyMatch(medio -> medio.getValor().equalsIgnoreCase(valor))
            )
            .findFirst()
            .orElse(null);
  }

  private void validarContactosUnicos(List<MedioContacto> contactos, Long id) {
    contactos.forEach(medio -> {
      PersonaDonante existente = buscarPorMedioContacto(medio.getValor());
      if (existente != null && !existente.getId().equals(id)) {
        throw new IllegalArgumentException("El medio de contacto '" + medio.getValor() + "' ya se encuentra registrado por otro donante");
      }
    });
  }

  private void actualizarDonanteSegunTipo(PersonaDonante donante, DonanteUpdateRequestDTO request) {
    if (donante instanceof PersonaHumana h) {
      if (request.nombre() != null) h.setNombre(request.nombre());
      if (request.apellido() != null) h.setApellido(request.apellido());
    } else if (donante instanceof PersonaJuridica j) {
      if (request.razonSocial() != null) j.setRazonSocial(request.razonSocial());
    }
  }


  public void procesarDonanteImportado(DonanteImportDTO donanteDTO) {

    PersonaDonante donanteExistente = this.buscarPorEmail(donanteDTO.email());
    PersonaDonante donanteImportado = this.personaDonanteMapper.parsearDonanteDTO(donanteDTO);

    if (donanteExistente != null) {
      //actualizar(donanteExistente, donanteImportado); TODO: habria que procesar el dto antes
    } else {
      //crearDonante(donanteImportado); TODO: habria que procesar el dto antes
    }
  }

  private PersonaDonante buscarPorEmail(String email) {
    return null;
  }

}