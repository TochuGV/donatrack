package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.dto.donantes.DonanteActivacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaJuridica.PersonaJuridicaCreateRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaJuridica.PersonaJuridicaImportadaRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaJuridica.PersonaJuridicaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaJuridica.PersonaJuridicaUpdateRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.usuario.VinculoUsuarioRequest;

import java.util.List;

public interface PersonaJuridicaService {
  DonanteActivacionResponse buscarParaActivacion(String contacto);
  List<PersonaJuridicaResponse> findAll();
  List<PersonaJuridicaResponse> buscar(String q);
  PersonaJuridicaResponse findById(Long id);
  PersonaJuridicaResponse findByUserId(Long id);
  PersonaJuridicaResponse create(PersonaJuridicaCreateRequest request);
  PersonaJuridicaResponse update(Long id, PersonaJuridicaUpdateRequest request);
  PersonaJuridicaResponse procesarDonanteImportado(PersonaJuridicaImportadaRequest request, Long importacionId);
  PersonaJuridicaResponse vincularUsuario(Long id, VinculoUsuarioRequest request);
  void delete(Long id);
}
