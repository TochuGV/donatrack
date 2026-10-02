package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import static ar.edu.utn.frba.ddsi.donaciones.utils.filtros.DonacionEspecificaciones.conIdDonante;
import static ar.edu.utn.frba.ddsi.donaciones.utils.filtros.DonacionEspecificaciones.creadaDesde;

import ar.edu.utn.frba.ddsi.donaciones.events.DonacionesEventPublisher;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.ReferenciaDonante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.TipoDonante;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.DonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.PersonaHumanaRepository;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.PersonaJuridicaRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.PersonaDonanteService;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Set;
import org.springframework.transaction.annotation.Transactional;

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
    LocalDateTime desde = LocalDate.now().minusDays(20).atStartOfDay();
    Specification<DonacionSegmentada> spec = Specification
        .where(creadaDesde(desde));
    List<ReferenciaDonante> activos = this.donacionRepository
        .findAll(spec).stream()
        .map(DonacionSegmentada::obtenerReferenciaDonante)
        .collect(Collectors.toSet()) //Saco repetidos
        .stream().toList();
    //diferencias a los donantes activos humanos de los juridicos
    List<Long> idDonantesActivosHumanos = activos
        .stream().filter(r -> r.tipo().equals(TipoDonante.HUMANA))
        .map(ReferenciaDonante::id).toList();
    List<Long> idDonantesActivosJuridicos = activos
        .stream().filter(r -> r.tipo().equals(TipoDonante.JURIDICA))
        .map(ReferenciaDonante::id).toList();
    //findByIdNotIn te permite buscar los elementos que no tengan algun id de la lista de ids que le pasas
    //De esta forma no tenes que llevar a memoria todos los donantes para saber cuales son activos y cuales no
    //NOTIFICAR INACTIVOS HUMANOS
    if (!idDonantesActivosHumanos.isEmpty()) {
      this.humanaRepository.findByIdNotIn(idDonantesActivosHumanos)
          .forEach(this.publisher::publicarNotificacionUsuarioInactivo);
    } else {
      this.humanaRepository.findAll()
          .forEach(this.publisher::publicarNotificacionUsuarioInactivo);
    }
    //NOTIFICAR INACTIVOS JURIDICOS
    if (!idDonantesActivosJuridicos.isEmpty()) {
      this.juridicaRepository.findByIdNotIn(idDonantesActivosJuridicos)
          .forEach(this.publisher::publicarNotificacionUsuarioInactivo);
    } else {
      this.juridicaRepository.findAll()
          .forEach(this.publisher::publicarNotificacionUsuarioInactivo);
    }
    //TODO: ACA SI QUERES NOTIFICAR A 100 PERSONAS, Y AL USARIO 10 FALLA, CORTA EL FLUJO ENTERO
    //PUEDE QUE HAYA QUE CAMBIAR LA EXCEPCION LANZADA POR publicarNotificacionUsuarioInactivo
  }
}
