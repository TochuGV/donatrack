package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.events.DonacionesEventPublisher;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.ReferenciaDonante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.TipoDonante;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.DonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.PersonaHumanaRepository;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.PersonaJuridicaRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.PersonaDonanteService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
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
