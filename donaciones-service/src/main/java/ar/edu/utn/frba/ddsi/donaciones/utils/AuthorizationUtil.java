package ar.edu.utn.frba.ddsi.donaciones.utils;

import ar.edu.utn.frba.ddsi.donaciones.models.repositories.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.PersonaHumanaRepository;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.PersonaJuridicaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AuthorizationUtil {
  private final PersonaHumanaRepository personaHumanaRepository;
  private final PersonaJuridicaRepository personaJuridicaRepository;
  private final EntidadBeneficiariaRepository entidadBeneficiariaRepository;

  public boolean esPersonaHumanaDelUsuario(Long personaId) {
    if (personaId == null) return false;
    return this.personaHumanaRepository.existsByIdAndUsuarioId(personaId, this.usuarioActual());
  }

  public boolean esPersonaJuridicaDelUsuario(Long personaId) {
    if (personaId == null) return false;
    return this.personaJuridicaRepository.existsByIdAndUsuarioId(personaId, this.usuarioActual());
  }

  public boolean esEntidadBeneficiariaDelUsuario(Long entidadId) {
    if (entidadId == null) return false;
    return this.entidadBeneficiariaRepository.existsByIdAndUsuarioId(entidadId, this.usuarioActual());
  }

  public Long usuarioActual() {
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    if (auth == null || !(auth.getPrincipal() instanceof Long userId)) return null;
    return userId;
  }
}
