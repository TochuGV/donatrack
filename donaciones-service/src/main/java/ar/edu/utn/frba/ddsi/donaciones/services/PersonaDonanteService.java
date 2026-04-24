package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante.DonanteImportDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.medioContacto.MedioContacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.Documento;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.PersonaHumana;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.PersonaJuridica;

public interface PersonaDonanteService {
    void procesarDonanteImportado(DonanteImportDTO donante);
    void createDonante();
    void getDonante();
    void updateDonante();
    void deleteDonante();
}
