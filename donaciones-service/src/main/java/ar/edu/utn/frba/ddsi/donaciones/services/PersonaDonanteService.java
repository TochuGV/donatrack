package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante.*;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaHumana.PersonaHumanaCreateRequestDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaHumana.PersonaHumanaUpdateRequestDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaJuridica.PersonaJuridicaCreateRequestDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaJuridica.PersonaJuridicaUpdateRequestDTO;

import java.util.List;

public interface PersonaDonanteService {
    List<DonanteResponseDTO> obtenerTodos();
    DonanteResponseDTO obtenerPorId(Long id);
    DonanteResponseDTO crear(PersonaHumanaCreateRequestDTO request);
    DonanteResponseDTO crear(PersonaJuridicaCreateRequestDTO request);
    DonanteResponseDTO crear(DonanteImportDTO request);
    DonanteResponseDTO actualizarPorId(Long id, PersonaHumanaUpdateRequestDTO request);
    DonanteResponseDTO actualizarPorId(Long id, PersonaJuridicaUpdateRequestDTO request);
    void eliminarPorId(Long id);
    void procesarDonanteImportado(DonanteImportDTO donante);
}
