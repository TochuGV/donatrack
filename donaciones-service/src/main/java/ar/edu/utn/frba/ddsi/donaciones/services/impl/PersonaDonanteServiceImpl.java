package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.donantes.DonanteContactoResponseDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.medioContacto.MedioContacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaHumana.PersonaHumana;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaJuridica.PersonaJuridica;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.PersonaHumanaRepository;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.PersonaJuridicaRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.PersonaDonanteService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PersonaDonanteServiceImpl implements PersonaDonanteService {
  private final PersonaHumanaRepository humanaRepository;
  private final PersonaJuridicaRepository juridicaRepository;

  public PersonaDonanteServiceImpl(PersonaHumanaRepository humanaRepository, PersonaJuridicaRepository juridicaRepository) {
    this.humanaRepository = humanaRepository;
    this.juridicaRepository = juridicaRepository;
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
}
