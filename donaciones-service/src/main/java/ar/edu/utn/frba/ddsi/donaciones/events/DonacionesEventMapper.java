package ar.edu.utn.frba.ddsi.donaciones.events;

import ar.edu.utn.frba.ddsi.donaciones.dto.usuario.VinculoUsuarioRequest;
import ar.edu.utn.frba.ddsi.donaciones.events.dto.*;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.medioContacto.MedioContacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaHumana.PersonaHumana;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaJuridica.PersonaJuridica;
import org.springframework.stereotype.Component;

@Component
public class DonacionesEventMapper {
  public DonanteInactivoEvent toEvent(PersonaHumana donante) {
    return new DonanteInactivoEvent(toDestinatarioEvent(donante));
  }

  public DonanteInactivoEvent toEvent(PersonaJuridica donante) {
    return new DonanteInactivoEvent(toDestinatarioEvent(donante));
  }

  public DonacionAsignadaEntidadEvent toEvent(EntidadBeneficiaria entidadBeneficiaria, Necesidad necesidad) {
    return new DonacionAsignadaEntidadEvent(
      toDestinatarioEvent(entidadBeneficiaria),
      necesidad.getDescripcion()
    );
  }

  public DonacionAsignadaDonanteEvent toEvent(PersonaHumana donante, Necesidad necesidad) {
    return new DonacionAsignadaDonanteEvent(
      toDestinatarioEvent(donante),
      necesidad.getEntidadBeneficiaria().getRazonSocial()
    );
  }

  public DonacionAsignadaDonanteEvent toEvent(PersonaJuridica donante, Necesidad necesidad) {
    return new DonacionAsignadaDonanteEvent(
      toDestinatarioEvent(donante),
      necesidad.getEntidadBeneficiaria().getRazonSocial()
    );
  }

  public MensajeBienvenidaEvent toEventHumana(PersonaHumana persona, VinculoUsuarioRequest usuarioRequest) {
    return new MensajeBienvenidaEvent(
      this.toDestinatarioEvent(persona),
      usuarioRequest.nombre(),
      usuarioRequest.contrasenia()
    );
  }

  public MensajeBienvenidaEvent toEventJuridica(PersonaJuridica persona, VinculoUsuarioRequest usuarioRequest) {
    return new MensajeBienvenidaEvent(
      this.toDestinatarioEvent(persona),
      usuarioRequest.nombre(),
      usuarioRequest.contrasenia()
    );
  }

  public MensajeBienvenidaEvent toEventEntidad(EntidadBeneficiaria persona, VinculoUsuarioRequest usuarioRequest) {
    return new MensajeBienvenidaEvent(
      this.toDestinatarioEvent(persona),
      usuarioRequest.nombre(),
      usuarioRequest.contrasenia()
    );
  }

  private DestinatarioEvent toDestinatarioEvent(PersonaHumana donante) {
    return new DestinatarioEvent(
      donante.getId(),
      "DONANTE_HUMANO",
      donante.getNombre(),
      toEvent(donante.obtenerMedioContactoPreferido())
    );
  }

  private DestinatarioEvent toDestinatarioEvent(PersonaJuridica donante) {
    return new DestinatarioEvent(
      donante.getId(),
      "DONANTE_JURIDICO",
      donante.getRazonSocial(),
      toEvent(donante.obtenerMediosContacto().getFirst())
    );
  }

  private DestinatarioEvent toDestinatarioEvent(EntidadBeneficiaria entidadBeneficiaria) {
    return new DestinatarioEvent(
      entidadBeneficiaria.getId(),
      "ENTIDAD_BENEFICIARIA",
      entidadBeneficiaria.getRazonSocial(),
      toEvent(entidadBeneficiaria.obtenerRepresentantes().getFirst().getMedioContacto())
    );
  }

  private MedioContactoEvent toEvent(MedioContacto medio) {
    return new MedioContactoEvent(
      medio.getTipo().name(),
      medio.getValor()
    );
  }
}
