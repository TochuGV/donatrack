package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.dto.personaJuridica.PersonaJuridicaCreateRequestDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaJuridica.PersonaJuridicaResponseDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaJuridica.PersonaJuridicaUpdateRequestDTO;

import java.util.List;

public interface PersonaJuridicaService {
  List<PersonaJuridicaResponseDTO> findAll();
  PersonaJuridicaResponseDTO findById(Long id);
  PersonaJuridicaResponseDTO create(PersonaJuridicaCreateRequestDTO request);
  PersonaJuridicaResponseDTO update(Long id, PersonaJuridicaUpdateRequestDTO request);
  PersonaJuridicaResponseDTO procesarDonanteImportado(PersonaJuridicaCreateRequestDTO juridicaCreateDTO);
  void delete(Long id);
}
