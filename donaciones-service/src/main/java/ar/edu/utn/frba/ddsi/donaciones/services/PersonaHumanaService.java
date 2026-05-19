package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.dto.personaHumana.PersonaHumanaResponseDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaHumana.PersonaHumanaCreateRequestDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaHumana.PersonaHumanaUpdateRequestDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaHumana.PersonaHumana;

import java.util.List;

public interface PersonaHumanaService {
  List<PersonaHumanaResponseDTO> findAll();
  PersonaHumanaResponseDTO findById(Long id);
  PersonaHumanaResponseDTO create(PersonaHumanaCreateRequestDTO request);
  PersonaHumanaResponseDTO update(Long id, PersonaHumanaUpdateRequestDTO request);
  void procesarDonanteImportado(PersonaHumanaCreateRequestDTO request);
  void delete(Long id);
  PersonaHumana buscarPorId(Long id);
}