package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.dto.donantes.DonanteActivacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaHumana.PersonaHumanaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaHumana.PersonaHumanaCreateRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaHumana.PersonaHumanaImportadaRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaHumana.PersonaHumanaUpdateRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.usuario.VinculoUsuarioRequest;

import java.util.List;

public interface PersonaHumanaService {
  DonanteActivacionResponse buscarParaActivacion(String contacto);
  List<PersonaHumanaResponse> findAll();
  List<PersonaHumanaResponse> buscar(String q);
  PersonaHumanaResponse findById(Long id);
  PersonaHumanaResponse findByUserId(Long id);
  PersonaHumanaResponse create(PersonaHumanaCreateRequest request);
  PersonaHumanaResponse update(Long id, PersonaHumanaUpdateRequest request);
  PersonaHumanaResponse procesarDonanteImportado(PersonaHumanaImportadaRequest request, Long importacionId);
  PersonaHumanaResponse vincularUsuario(Long id, VinculoUsuarioRequest request);
  void delete(Long id);
}
