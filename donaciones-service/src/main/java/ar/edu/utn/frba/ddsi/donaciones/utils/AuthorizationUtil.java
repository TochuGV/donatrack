package ar.edu.utn.frba.ddsi.donaciones.utils;

import ar.edu.utn.frba.ddsi.donaciones.models.repositories.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.PersonaHumanaRepository;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.PersonaJuridicaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AuthorizationUtil {
  private final PersonaHumanaRepository personaHumanaRepository;
  private final PersonaJuridicaRepository personaJuridicaRepository;
  private final EntidadBeneficiariaRepository entidadBeneficiariaRepository;

  public boolean esPersonaHumanaDelUsuario(Long personaId, Long usuarioId) {
    return this.personaHumanaRepository.existsByIdAndUsuarioId(personaId, usuarioId);
  }

  public boolean esPersonaJuridicaDelUsuario(Long personaId, Long usuarioId) {
    return this.personaJuridicaRepository.existsByIdAndUsuarioId(personaId, usuarioId);
  }

  public boolean esEntidadBeneficiariaDelUsuario(Long entidadId, Long usuarioId) {
    return this.entidadBeneficiariaRepository.existsByIdAndUsuarioId(entidadId, usuarioId);
  }
}
