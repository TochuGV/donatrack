package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.donantes.DonanteContactoResponseDTO;
import ar.edu.utn.frba.ddsi.donaciones.events.DonacionesEventPublisher;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.medioContacto.MedioContacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.ReferenciaDonante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.TipoDonante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaHumana.PersonaHumana;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaJuridica.PersonaJuridica;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.DonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.PersonaHumanaRepository;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.PersonaJuridicaRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.PersonaDonanteService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@Service
public class PersonaDonanteServiceImpl implements PersonaDonanteService {
  private final PersonaHumanaRepository humanaRepository;
  private final PersonaJuridicaRepository juridicaRepository;
  private final DonacionRepository donacionRepository;
  private final DonacionesEventPublisher publisher;

  public PersonaDonanteServiceImpl(PersonaHumanaRepository humanaRepository, PersonaJuridicaRepository juridicaRepository, DonacionRepository donacionRepository, DonacionesEventPublisher publisher) {
    this.humanaRepository = humanaRepository;
    this.juridicaRepository = juridicaRepository;
    this.donacionRepository = donacionRepository;
    this.publisher = publisher;
  }

  @Override
  public DonanteContactoResponseDTO findContacto(String tipo, Long id){
    String alias;
    MedioContacto contacto = null;

    if("juridica".equalsIgnoreCase(tipo)){
      PersonaJuridica donante = this.juridicaRepository.findById(id)
              .orElseThrow(() -> new RuntimeException("No se encontró la persona jurídica con ID: " + id));
      alias = donante.getRazonSocial();
      contacto = donante.obtenerMediosContacto().getFirst();
    } else if ("humana".equalsIgnoreCase(tipo)) {
      PersonaHumana donante = this.humanaRepository.findById(id)
              .orElseThrow(() -> new RuntimeException("No se encontró la persona humana con ID: " + id));
      alias = donante.getNombre() + " " + donante.getApellido();

      List<MedioContacto> contactos = donante.obtenerMediosContacto();

      contacto = contactos.stream()
              .filter(MedioContacto::isEsPreferido)
              .findFirst()
              .orElseGet(() -> contactos.isEmpty() ? null : contactos.getFirst());
    } else {
      throw new RuntimeException("Tipo de donante no válido: " + tipo);
    }

    if (contacto == null) throw new RuntimeException("El donante no tiene medios de contacto registrados");

    return new DonanteContactoResponseDTO(
            alias,
            contacto.getTipo().name(),
            contacto.getValor()
    );
  }

  @Override
  public void notificarDonantesInactivos() {
    Set<ReferenciaDonante> activos = this.donacionRepository.obtenerReferenciasDonantesActivosDesde(LocalDate.now().minusDays(20));
    this.humanaRepository.findAll().stream()
      .filter(donante -> !activos.contains(new ReferenciaDonante(TipoDonante.HUMANA, donante.getId())))
      .forEach(this.publisher::publicarNotificacionUsuarioInactivo);
    this.juridicaRepository.findAll().stream()
      .filter(donante -> !activos.contains(new ReferenciaDonante(TipoDonante.JURIDICA, donante.getId())))
      .forEach(this.publisher::publicarNotificacionUsuarioInactivo);
  }
}
