package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante.DonanteImportDTO;

public interface PersonaDonanteService {
    void procesarDonanteImportado(DonanteImportDTO donante);
    void createDonante();
    void getDonante();
    void updateDonante();
    void deleteDonante();
}
