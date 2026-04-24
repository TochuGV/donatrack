package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante.DonanteImportDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.medioContacto.MedioContacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.Documento;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.PersonaDonante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.PersonaHumana;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.PersonaJuridica;

import java.util.List;

public interface PersonaDonanteService {
    //void procesarDonanteImportado(DonanteImportDTO donante)
    List<PersonaDonante> obtenerTodos();
    PersonaDonante obtenerPorMedioContacto(String valor);
    void crearHumana(PersonaHumana humana); // Posible DTO
    void crearJuridica(PersonaJuridica juridica); // Posible DTO
    void actualizarPorMedioContacto(String valor, PersonaDonante datosNuevos); // Posible DTO
    void darDeBajaPorMedioContacto(String valor);
}
