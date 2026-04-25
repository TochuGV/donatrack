package ar.edu.utn.frba.ddsi.donaciones.services.impl;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante.DonanteImportDTO;
import ar.edu.utn.frba.ddsi.donaciones.mappers.PersonaDonanteMapper;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.medioContacto.CorreoEstrategia;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.medioContacto.MedioContacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.medioContacto.TelefonoEstrategia;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.*;
import ar.edu.utn.frba.ddsi.donaciones.services.PersonaDonanteService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class PersonaDonanteServiceImpl implements PersonaDonanteService {

  private List<PersonaDonante> donantesGuardados = new ArrayList<>(); // Simulacion de almacenamiento, para simular validaciones
  private final PersonaDonanteMapper donorMapper; // Inyectado por constructor

  public PersonaDonanteServiceImpl(PersonaDonanteMapper donorMapper) {
    this.donorMapper = donorMapper;
  }

  public void procesarDonanteImportado(DonanteImportDTO donanteDTO) {

    PersonaDonante donanteExistente = this.buscarPorEmail(donanteDTO.email());
    PersonaDonante donanteImportado = donorMapper.parsearDonanteDTO(donanteDTO);

    if (donanteExistente != null) {
      //actualizar(donanteExistente, donanteImportado);
    } else {
      //crearDonante(donanteImportado);
    }
  }

    private PersonaDonante buscarPorEmail(String email) {
        return null;
    }

    public void createDonante() {

    }

    public void getDonante() {

    }

    public void updateDonante() {

    }

    public void deleteDonante() {

    }
}
