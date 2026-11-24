package ar.edu.utn.frba.ddsi.donaciones.utils;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.DonacionUpdateRequest;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.TipoDonante;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.DonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.PersonaHumanaRepository;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.PersonaJuridicaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component("authorizationUtil")
@RequiredArgsConstructor
public class AuthorizationUtil {
  private final PersonaHumanaRepository personaHumanaRepository;
  private final PersonaJuridicaRepository personaJuridicaRepository;
  private final EntidadBeneficiariaRepository entidadBeneficiariaRepository;
  private final DonacionRepository donacionRepository;

  public boolean esPersonaHumanaDelUsuario(Long personaId) {
    if (personaId == null) return false;
    return this.personaHumanaRepository.existsByIdAndUsuarioId(personaId, this.usuarioActual());
  }

  public boolean esPersonaJuridicaDelUsuario(Long personaId) {
    if (personaId == null) return false;
    return this.personaJuridicaRepository.existsByIdAndUsuarioId(personaId, this.usuarioActual());
  }

  public boolean esDonanteDelUsuario(Long donanteId, TipoDonante tipoDonante) {
    if (donanteId == null || tipoDonante == null) return false;
    return switch (tipoDonante) {
      case HUMANA -> this.esPersonaHumanaDelUsuario(donanteId);
      case JURIDICA -> this.esPersonaJuridicaDelUsuario(donanteId);
    };
  }

  public boolean esEntidadBeneficiariaDelUsuario(Long entidadId) {
    if (entidadId == null) return false;
    return this.entidadBeneficiariaRepository.existsByIdAndUsuarioId(entidadId, this.usuarioActual());
  }

  public boolean esDonacionDeEntidadDelUsuario(Long donacionId) {
    Long userId = this.usuarioActual();
    if (donacionId == null || userId == null) return false;
    return this.donacionRepository.perteneceAEntidadDelUsuario(donacionId, userId);
  }

  public boolean puedeActualizarDonacion(Long donacionId, DonacionUpdateRequest request) {
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    if (auth == null || !auth.isAuthenticated() || request == null) {
      return false;
    }

    if (tieneAuthority(auth, "ROLE_ADMIN") && tieneAuthority(auth, "EDITAR_DONACION")) {
      return true;
    }

    boolean esEntidadAutorizada = tieneAuthority(auth, "ROLE_ENTIDAD_BENEFICIARIA")
        && tieneAuthority(auth, "CONFIRMAR_ENTREGA");
    boolean soloUrlFoto = request.nuevoEstado() == null
        && request.motivo() == null
        && request.urlFoto() != null;

    return esEntidadAutorizada && soloUrlFoto && this.esDonacionDeEntidadDelUsuario(donacionId);
  }

  public Long usuarioActual() {
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    if (auth == null || !(auth.getPrincipal() instanceof Long userId)) return null;
    return userId;
  }

  private boolean tieneAuthority(Authentication auth, String authority) {
    return auth.getAuthorities().stream()
        .anyMatch(a -> authority.equals(a.getAuthority()));
  }
}
